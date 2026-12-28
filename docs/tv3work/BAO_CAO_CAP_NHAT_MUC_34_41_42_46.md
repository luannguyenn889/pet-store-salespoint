# Báo cáo Cập nhật Thiết kế, Đối chiếu ERD MySQL & Minh chứng Kiểm thử Toàn Hệ Thống

> Đồng bộ 100% với mã nguồn thực tế sau khi tích hợp cả 3 thành viên (TV1 · TV2 · TV3) trên nhánh `feature/dev` (Java 21 · Spring Boot 3.3.4 · Salespoint 10.0.0 · MySQL 8.0.45).

---

## 1. Mục 3.4 — Sơ đồ Trạng thái Vòng đời Đơn hàng (`Order`)

- **Nguồn sơ đồ đã cập nhật:** `docs/tv3work/so-do/01-trang-thai.puml`
- **Luồng thực tế trong mã nguồn:**
  1. `CheckoutService.checkout(cart, paymentType)` chạy trong `@Transactional(isolation = Isolation.READ_COMMITTED)`, sắp xếp và khóa bi quan từng sản phẩm (`InventoryService.lockProductForStockUpdate`), sau đó kiểm tra hợp lệ toàn giỏ (`InventoryService.validateStockForCart`).
  2. Gọi `OrderService.createAndCompleteOrder(currentCart, paymentType)`:
     - Khởi tạo `Order` ở trạng thái **`OPEN`** gắn với `UserAccountIdentifier` từ `CurrentUserService` và `PaymentType.toPaymentMethod()`.
     - Thêm từng `OrderLine` (snapshot tên và thành tiền dòng) và thêm `ChargeLine` `0 VND` (`"Không phụ phí"`) để tránh lỗi lệch đơn vị tiền tệ `VND/EUR` trong `Order.getTotal()` của Salespoint 10.
     - Gọi `orderManagement.save(order)` → `orderManagement.payOrder(order)` chuyển sang **`PAID`** (tự động ghi nhận `accountancy_entry`).
     - Gọi `orderManagement.completeOrder(order)` chuyển sang **`COMPLETED`**; Salespoint `InventoryListeners` lắng nghe sự kiện `OrderCompleted` và trừ tồn kho tại **một nơi duy nhất**.
  3. **Xử lý lỗi / Rollback:** Nếu thiếu tồn kho (`InsufficientStockException` hoặc `OrderCompletionFailure`) hay lỗi CSDL giữa chừng, toàn bộ `@Transactional` rollback → không lưu đơn dở dang, không trừ tồn kho (`BR-07`), giỏ hàng của nhân viên vẫn được giữ nguyên (`BR-06`).

---

## 2. Mục 4.1 & 4.2 — Kiến trúc Hệ thống & Sơ đồ Thành phần

- **Nguồn sơ đồ đã cập nhật:** `docs/tv3work/so-do/02-thanh-phan.puml` và `docs/tv3work/so-do/03-lop-thiet-ke.puml`
- **Cấu trúc package thực tế (`org.example`):**

| Package | Thành phần chính | Trách nhiệm |
| :--- | :--- | :--- |
| `org.example.config` | `SecurityConfig`, `DemoAccounts`, `PetShopDataInitializer` | Cấu hình phân quyền Spring Security (BCrypt, CSRF, HTTP 403) và khởi tạo dữ liệu mẫu. |
| `org.example.account` | `AccountController`, `CurrentUserService` | Đăng nhập/đăng xuất (`FR-01`), lấy tài khoản hiện tại, tổng hợp **Dashboard dữ liệu thật** (`GET /`). |
| `org.example.catalog` | `CatalogController`, `CatalogService`, `PetProduct`, `PetProductCatalog`, `PetProductSpecification` | Danh mục sản phẩm thú cưng (`FR-03`, `FR-04`, `EX-04`), ngừng kinh doanh không xóa cứng (`BR-08`). |
| `org.example.inventory` | `InventoryController`, `InventoryService`, `StockReceipt`, `StockReceiptRepository`, `InventoryItemView` | Xem tồn kho (`FR-05`), nhập hàng lưu phiếu `StockReceipt` (`FR-06`, `BR-12`), khóa & kiểm tra tồn trước bán (`BR-05`, `BR-06`). |
| `org.example.cart` | `CartController`, `CartService`, `CartSessionFilter`, `CartItemView` | Lập giỏ hàng trong session (`FR-07`), tính thành tiền & tổng tiền phía server (`FR-08`, `BR-04`). |
| `org.example.checkout` | `CheckoutController`, `CheckoutService` | Xác nhận thanh toán mô phỏng (`FR-09`) và điều phối giao dịch nguyên tử cùng `InventoryService` & `OrderService` (`FR-11`). |
| `org.example.order` | `OrderController`, `OrderService`, `PaymentType`, `OrderViews`, `OrderNotFoundException` | Lưu đơn hoàn tất (`FR-10`), tra cứu lịch sử & chi tiết hóa đơn theo quyền sở hữu (`FR-12`, `BR-10`), tổng hợp số liệu Dashboard. |

- **Điểm đồng bộ quan trọng giữa TV2 và TV3:**
  - `CheckoutService` **không** gọi trực tiếp `OrderManagement` mà ủy quyền cho `OrderService.createAndCompleteOrder(currentCart, paymentType)`.
  - Trừ tồn kho chỉ thực hiện **một lần duy nhất** thông qua cơ chế `OrderCompleted` của Salespoint khi `completeOrder()` chạy thành công trong cùng transaction.

---

## 3. Mục 4.6 — Đối chiếu ERD với MySQL 8.0.45 Thực tế

- **Nguồn sơ đồ ERD đã cập nhật:** `docs/tv3work/so-do/04-du-lieu.puml`
- Kết quả truy vấn trực tiếp `information_schema.COLUMNS` trên CSDL `petshop_salespoint` (MySQL `8.0.45`, Hibernate `6.5.3`, Salespoint `10.0.0`):

| Bảng thực tế trong MySQL | Cột chính & kiểu dữ liệu thực tế | Khác biệt so với bản nháp `schema.sql` ban đầu |
| :--- | :--- | :--- |
| `user_account` | `user_account_id` (PK), `username` (UNI), `value` (BCrypt), `email` (UNI), `firstname`, `lastname`, `enabled` (`bit(1)`) | Cột mật khẩu thực tế tên là **`value`**, không phải `password`. |
| `user_account_roles` | `user_account_user_account_id` (FK), `name` | Tên cột thực tế là `user_account_user_account_id` và `name` (không phải `user_account_id` / `roles`). |
| `product` | `product_id` (PK), `dtype`, `sku` (UNI), `name`, `price`, `metric` (`tinyint`), `product_category` (ENUM), `pet_type` (ENUM), `weight_grams`, `expiry_date`, `active` (`bit(1)`), `description` | Khớp mô hình `SINGLE_TABLE`; `metric` lưu dạng `tinyint`. |
| `unique_inventory_item` | `inventory_item_id` (PK), `product_product_id` (UNI FK), `quantity_amount` (`decimal(38,2)`), `quantity_metric` (`tinyint`) | Tên bảng thực tế là **`unique_inventory_item`** (không phải `inventory_item`), khóa ngoại là `product_product_id`. |
| `stock_receipt` | `id` (`bigint` PK), `product_id`, `product_sku`, `product_name`, `quantity_added`, `performed_by`, `created_at`, `note` | Bảng do nhóm tự tạo (TV1), khớp thiết kế. |
| `orders` | `order_id` (PK), `user_account_id`, `date_created`, `order_status` (`enum('CANCELED','COMPLETED','OPEN','PAID')`), `payment_method` (`longblob`) | Trạng thái hủy viết 1 chữ L (`CANCELED`); `payment_method` lưu `longblob`. |
| `orders_order_lines` | `order_lines_order_line_id` (PK, FK), `order_order_id` (FK) | **Bảng trung gian** nối `orders` và `order_line` do Hibernate/Salespoint sinh ra. |
| `order_line` | `order_line_id` (PK), `product_id`, `product_name`, `price`, `quantity_amount`, `quantity_metric` | **Không có cột `order_id` trực tiếp** (liên kết qua `orders_order_lines`); cột `price` lưu thành tiền cả dòng. |
| `charge_line` & `orders_charge_lines` | `id` (PK), `description`, `price` | Lưu dòng phụ phí `0 VND` (`"Không phụ phí"`) để đồng nhất tiền tệ `VND` trong `Order.getTotal()`. |
| `accountancy_entry` | `accountancy_entry_id` (PK), `dtype`, `date`, `description`, `value`, `order_id`, `payment_method`, `user_account_id` | Bảng kế toán của Salespoint tự ghi nhận khi `payOrder()` chạy thành công. |

---

## 4. Minh chứng Dashboard & Kết quả Kiểm thử Toàn Hệ Thống

### 4.1 Cập nhật Dashboard (`GET /`)
- Đã thay thế hoàn toàn trang khung ban đầu bằng Dashboard hiển thị **dữ liệu thật** từ `InventoryService` và `OrderService`:
  - **4 thẻ KPI:** Doanh thu hôm nay (phân phạm vi theo vai trò), Số đơn hoàn tất hôm nay (kèm phân loại Tiền mặt / CK / Thẻ), Số SKU sắp hết/hết hàng (`0–5`), Số SKU cảnh báo hạn dùng (hết hạn & còn `≤ 15 ngày`).
  - **Cảnh báo tự động:** Banner cảnh báo chỉ hiện khi có hàng sắp hết/hết hoặc sắp/đã hết hạn.
  - **Bảng Đơn hàng gần đây (5 đơn mới nhất):** Tuân thủ `BR-10` (`MANAGER` thấy tất cả, `STAFF` chỉ thấy đơn của mình).
  - **Danh sách Cần nhập bổ sung:** Top 5 sản phẩm đang kinh doanh có tồn kho thấp nhất.

### 4.2 Kết quả kiểm thử của bản tích hợp ngày 24/12/2026
- **Lệnh chạy:** `mvn test -Dtest=*Test,AccountSecurityMySqlIT,OrderFlowAndHistoryMySqlIT`
- **Ngày chạy:** 24/12/2026 — Nhánh `feature/dev`
- **Tổng kết:** **55 / 55 PASS** (`Failures: 0, Errors: 0, Skipped: 0`, `BUILD SUCCESS`)

| Lớp kiểm thử | Môi trường DB | Số ca chạy | Kết quả | Phạm vi kiểm chứng |
| :--- | :---: | :---: | :---: | :--- |
| `AccountSecurityMySqlIT` | **MySQL 8.0.45** | 8 | ✅ PASS | FR-01, FR-02, BCrypt trên bảng `user_account` thực tế |
| `AccountSecurityTest` | H2 | 7 | ✅ PASS | Đăng nhập, đăng xuất, vô hiệu hóa, phân quyền 403, CSRF |
| `CatalogManagementTest` | H2 | 5 | ✅ PASS | FR-03, FR-04, EX-04, SKU trùng, ngừng kinh doanh |
| `InventoryManagementTest` | H2 | 4 | ✅ PASS | FR-05, FR-06, `StockReceipt`, số lượng nhập > 0 |
| Giỏ hàng tại thời điểm tích hợp | H2 | 9 | ✅ PASS | FR-07, FR-08, chặn hàng hết hạn/ngừng bán/hết hàng |
| Thanh toán tại thời điểm tích hợp | H2 | 10 | ✅ PASS | FR-09, FR-11, rollback khi thiếu tồn, chống bán âm |
| `OrderFlowAndHistoryMySqlIT` | **MySQL 8.0.45** | 7 | ✅ PASS | FR-10, FR-12, `orders`/`order_line` snapshot, lỗi không trừ kho |
| `OrderFlowAndHistoryTest` | H2 | 5 | ✅ PASS | Snapshot giá `BR-08`, quyền sở hữu `BR-10` (403), mã sai (404) |
| **TỔNG CỘNG** | **H2 + MySQL** | **55** | **✅ 100%** | **Toàn bộ FR-01 → FR-12 & EX-04** |

Phần giỏ hàng và thanh toán của bản hiện tại dùng [20 ca kiểm thử theo kịch bản](../tv2work/BO_KICH_BAN_KIEM_THU.md).

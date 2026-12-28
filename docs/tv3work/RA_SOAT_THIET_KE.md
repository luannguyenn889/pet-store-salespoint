# Rà soát thiết kế tài khoản, phân quyền và bán hàng

**Cập nhật ngày 24/12/2026** · Nhánh `feature/dev` · Mã nguồn `5c6b8fa`

Cả 12 chức năng đã được tích hợp. Tám bộ kiểm thử ghi nhận 55 ca đạt. Bốn sơ đồ đã được cập nhật và xuất lại ngày 24/12/2026.

## 1. Hình dùng cho báo cáo

[PDF bốn trang](SO_DO_BAO_CAO.pdf) trình bày các hình theo thứ tự trong báo cáo. Dùng ảnh PNG để chèn vào Word.

| Mục | Sơ đồ | Ảnh | Nguồn |
|---|---|---|---|
| 3.4 | Vòng đời đơn hàng | [PNG](so-do/01-trang-thai.png) | [PlantUML](so-do/01-trang-thai.puml) |
| 4.1–4.2 | Thành phần hệ thống | [PNG](so-do/02-thanh-phan.png) | [PlantUML](so-do/02-thanh-phan.puml) |
| 4.3 | Thiết kế lớp | [PNG](so-do/03-lop-thiet-ke.png) | [PlantUML](so-do/03-lop-thiet-ke.puml) |
| 4.6 | Mô hình dữ liệu | [PNG](so-do/04-du-lieu.png) | [PlantUML](so-do/04-du-lieu.puml) |

## 2. Đối chiếu sơ đồ với mã nguồn

### 2.1. Vòng đời đơn hàng

Khi nhân viên xác nhận thanh toán, [CheckoutService.checkout()](../../petshopsalepoint/src/main/java/org/example/checkout/CheckoutService.java) kiểm tra giỏ hàng và phương thức thanh toán. Dịch vụ khóa từng sản phẩm theo thứ tự mã định danh, lấy lại giá hiện hành, lập lại giỏ và kiểm tra tồn kho. Nếu số lượng vượt tồn ở bước này, hệ thống từ chối trước khi tạo đơn.

[OrderService.createAndCompleteOrder()](../../petshopsalepoint/src/main/java/org/example/order/OrderService.java) xác định người bán từ phiên đăng nhập và tạo đơn. Phương thức nội bộ `savePayAndComplete()` lần lượt gọi `save()`, `payOrder()` và `completeOrder()` của Salespoint. Đơn đi qua ba trạng thái `OPEN → PAID → COMPLETED`. Salespoint trừ kho khi hoàn tất đơn trong cùng giao dịch.

`ROLLBACK` là kết quả xử lý lỗi của giao dịch. Hình 3.4 dùng ghi chú để tránh nhầm với trạng thái lưu trong `orders.order_status`. MySQL chỉ cho phép `OPEN`, `PAID`, `COMPLETED` và `CANCELED`. Khi giao dịch bị hoàn tác, hệ thống không ghi thêm đơn và không làm giảm tồn kho. Hủy đơn chủ động nằm ngoài luồng bán hiện tại.

### 2.2. Thành phần và phân quyền

- [CurrentUserService](../../petshopsalepoint/src/main/java/org/example/account/CurrentUserService.java) lấy người đang đăng nhập qua `AuthenticationManagement.getCurrentUser()`. Sơ đồ thành phần đã thể hiện quan hệ phụ thuộc này.
- `OrderService` dùng `UserAccountManagement` để tra tên người bán. Quản lý xem được các đơn đã hoàn tất của cửa hàng. Nhân viên chỉ xem được đơn đã hoàn tất của mình.
- [AccountController.home()](../../petshopsalepoint/src/main/java/org/example/account/AccountController.java) lấy thông tin kho qua `InventoryService.getInventoryViews(null)` và số liệu đơn hàng qua `OrderService.getDashboardSummary()`. Số liệu đơn trên trang chủ cũng tuân theo phạm vi xem của từng vai trò.

### 2.3. Lớp thiết kế

| Lớp | Trách nhiệm trên hình 4.3 |
|---|---|
| [CheckoutController](../../petshopsalepoint/src/main/java/org/example/checkout/CheckoutController.java) | Phương thức `checkout()` nhận bốn tham số. Hình đã bổ sung `RedirectAttributes redirect` sau `rawPaymentType`. |
| `CheckoutService` | Điều phối giao dịch, gọi `InventoryService` để khóa và kiểm tra hàng, chuyển giỏ đã kiểm tra cùng `PaymentType` sang `OrderService`, rồi trả về `Receipt`. |
| `OrderService` | Gọi `OrderManagement` để lưu, thanh toán và hoàn tất đơn. Hình đã bổ sung quan hệ phụ thuộc vào `UserAccountManagement` khi tra tên người bán. |
| `OrderController` | Gọi `findVisibleOrders()` và `getVisibleOrder()` để lấy danh sách và chi tiết theo quyền. |

Khi ghép với [sơ đồ chung](../UML_PLANTUML.md), dùng chữ ký `createAndCompleteOrder(Cart, PaymentType)` cho luồng tại quầy. Bản thiết kế ban đầu dùng `ValidatedLine` và giao việc gọi `payOrder()` cho `CheckoutService`. Hai chi tiết này đã thay đổi khi triển khai.

### 2.4. Đối chiếu dữ liệu trên MySQL

Ngày 24/12, đã kiểm tra cột, khóa và bảng nối trong `information_schema.COLUMNS` và `information_schema.KEY_COLUMN_USAGE` của cơ sở dữ liệu `petshop_salespoint` trên MySQL 8.0.45.

| Dữ liệu | Kết quả đối chiếu |
|---|---|
| Tài khoản và vai trò | `user_account_roles.user_account_user_account_id` là khóa ngoại tới `user_account`. Hai cột `username` và `email` có ràng buộc duy nhất. |
| Đơn hàng | `orders.payment_method` có kiểu `LONGBLOB`. Cột `user_account_id` lưu mã người bán, không có khóa ngoại trực tiếp tới `user_account`. |
| Dòng đơn | `orders_order_lines` liên kết `orders` với `order_line` qua hai khóa ngoại. Bảng `order_line` lưu tên sản phẩm, số lượng và thành tiền tại thời điểm bán. |
| Phụ phí | ERD đã tách `charge_line` và bảng nối `orders_charge_lines` với hai cột `order_order_id` và `charge_lines_id`. |
| Sản phẩm và tồn kho | `product.sku` là `VARCHAR(50)` và có ràng buộc duy nhất. `unique_inventory_item.product_product_id` vừa là khóa ngoại vừa có ràng buộc duy nhất. |
| Phiếu nhập | `stock_receipt` đã được triển khai. Cột `product_sku` có kiểu `VARCHAR(50)`. Cột `performed_by` là `VARCHAR(100)`. |

## 3. Minh chứng và kết quả kiểm thử

Theo [minh chứng của TV2](../tv2work/minh-chung/README.md), trước khi bán, kho có 12 gói CAT-01. Nhân viên bán 3 gói với giá 50.000 đồng/gói. Đơn hoàn tất có tổng tiền 150.000 đồng và kho còn 9 gói. Lần bán tiếp theo yêu cầu 10 gói bị từ chối. Quản lý xem được đơn, nhân viên khác không mở được chi tiết đơn của người bán.

Kết quả dưới đây là lượt Maven ghi nhận lúc 07:18 ngày 24/12/2026 trên bản tích hợp tại thời điểm rà soát. Bản hiện tại dùng [kịch bản thủ công cho Cart và Checkout](../tv2work/BO_KICH_BAN_KIEM_THU.md).

| Phạm vi | Bộ kiểm thử | Số ca đạt |
|---|---|---:|
| Tài khoản và phân quyền | AccountSecurityTest | 7/7 |
| Sản phẩm và tồn kho | CatalogManagementTest, InventoryManagementTest | 9/9 |
| Giỏ hàng và thanh toán | Hai bộ giỏ hàng và thanh toán ở bản tích hợp ngày 24/12 | 19/19 |
| Đơn hàng và lịch sử | OrderFlowAndHistoryTest | 5/5 |
| Tích hợp MySQL | AccountSecurityMySqlIT, OrderFlowAndHistoryMySqlIT | 15/15 |
| **Tổng** | **40 ca H2 và 15 ca MySQL** | **55/55** |

Không có ca lỗi, thất bại hoặc bị bỏ qua trong tám bộ trên. Các ca hoàn tác và hai nhân viên cùng bán đơn vị hàng cuối được đối chiếu trong [bộ minh chứng hiện tại](../tv2work/minh-chung/README.md). Kết quả trên lấy từ báo cáo có sẵn, chưa bao gồm kiểm tra trực quan giao diện Dashboard theo từng vai trò.

## 4. Việc còn lại trước khi chốt báo cáo

- [x] Đối chiếu luồng thanh toán, trừ kho, quyền xem đơn và số liệu trang chủ với mã nguồn đã tích hợp.
- [x] Kiểm tra các bảng, kiểu dữ liệu và khóa liên quan đến đơn hàng, tồn kho và phiếu nhập trên MySQL.
- [x] Kiểm tra báo cáo H2 và MySQL. Tài liệu liên quan gồm [minh chứng tài khoản](MINH_CHUNG_FR01_FR02.md), [minh chứng đơn hàng](MINH_CHUNG_FR10_FR12.md) và minh chứng bán hàng của TV2.
- [x] Chỉnh bốn nguồn PlantUML theo mục 2.
- [ ] Đồng bộ các thay đổi với [tài liệu phân tích và thiết kế](TV3_PHAN_TICH_VA_THIET_KE.md) cùng sơ đồ chung.
- [x] Xuất lại bốn ảnh PNG và PDF, kiểm tra chữ, đường nối và bố cục trước khi chèn vào Word.
- [ ] Đối chiếu số liệu trang chủ với đơn đã hoàn tất trong ngày ở cả hai vai trò và lưu ảnh minh chứng.

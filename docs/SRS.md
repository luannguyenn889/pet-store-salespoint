# ĐẶC TẢ YÊU CẦU PHẦN MỀM (SRS)
## Hệ thống Quản lý Bán hàng Cửa hàng Đồ dùng Thú cưng (Pet Shop Salespoint)

| Thông tin | Chi tiết |
| :--- | :--- |
| **Học phần** | Phát triển phần mềm hướng đối tượng (OOSD) |
| **Đề tài** | Số 11 — Quản lý cửa hàng đồ dùng thú cưng |
| **Nhóm thực hiện** | Nhóm 11 |
| **Giảng viên hướng dẫn** | ThS. Phạm Văn Việt |
| **Repository Git** | https://github.com/luannguyenn889/pet-store-salespoint |
| **Công nghệ cốt lõi** | Java 21, Spring Boot 3.3.4, Salespoint Framework 10.0.0, Spring Data JPA (Hibernate), MySQL (JDBC), Thymeleaf |
| **Phiên bản tài liệu** | 1.1 (Đồng bộ Q01 & Khung báo cáo) |

### Phân công thành viên
| STT | Họ và tên sinh viên | Mã SV | Vai trò / Nhiệm vụ chính |
| :---: | :--- | :--- | :--- |
| 1 | Trần Minh Vương | 4651050329 | TV1: Danh mục sản phẩm, tồn kho và nhập hàng (FR-03–FR-06, bộ lọc EX-04), kiểm thử và tổng hợp UML |
| 2 | Trương Thị Thùy Trang | 4651050283 | TV2: Giỏ hàng, tính tiền, xác nhận bán và cập nhật tồn kho (FR-07, FR-08, FR-09, FR-11), kiểm thử giao dịch |
| 3 | Nguyễn Hồ Thế Luân | 4651050387 | TV3: Tài khoản, phân quyền, lưu đơn và tra cứu lịch sử đơn (FR-01, FR-02, FR-10, FR-12), giao diện chung và kiểm thử H2/MySQL |

### Danh mục từ viết tắt
| Từ viết tắt | Nghĩa đầy đủ |
| :--- | :--- |
| **OOSE** | Object-Oriented Software Engineering (Phát triển phần mềm hướng đối tượng) |
| **PoS** | Point of Sale (Điểm bán hàng / Quản lý bán hàng) |
| **FR / NFR** | Functional Requirement / Non-Functional Requirement |
| **BR** | Business Rule (Quy tắc nghiệp vụ) |
| **UC** | Use Case |
| **SKU** | Stock Keeping Unit (Mã đơn vị lưu kho / Mã sản phẩm) |

---

## 1. Giới thiệu & Bối cảnh bài toán

### 1.1 Bối cảnh (Đề tài số 11)
Một cửa hàng đồ dùng thú cưng quy mô nhỏ hoạt động tại một điểm bán, kinh doanh đa dạng các nhóm sản phẩm gồm **thức ăn** (hạt khô, pate, bánh thưởng), **đồ chơi** (bóng, cần câu mèo, đồ gặm) và **phụ kiện** (vòng cổ, dây dắt, chuồng, cát vệ sinh, sữa tắm) cho các loại thú cưng: chó, mèo, chim, cá, thú nhỏ.

Hiện tại, cửa hàng đang quản lý danh mục sản phẩm, tồn kho, nhập hàng và lập hóa đơn bán hàng thủ công hoặc bằng bảng tính rời rạc, dễ gây sai sót khi:
- Nhầm lẫn sản phẩm dành cho các loại thú cưng khác nhau.
- Không kiểm soát được trọng lượng quy cách và hạn sử dụng (đặc biệt với nhóm thức ăn thú cưng).
- Bán vượt quá số lượng tồn kho thực tế hoặc tính nhầm tổng tiền đơn hàng.
- Khó tra cứu lại lịch sử hóa đơn và đơn giá tại thời điểm bán.

### 1.2 Mục tiêu hệ thống
Xây dựng ứng dụng web quản lý bán hàng hướng đối tượng trên nền **Salespoint Framework**, đáp ứng đầy đủ quy trình nghiệp vụ bán hàng tại quầy (PoS) và quản lý cửa hàng:
- Tận dụng đúng các module nền tảng của Salespoint (`Catalog`, `Inventory`, `Orders`, `User Accounts`).
- Mở rộng mô hình miền nghiệp vụ phù hợp đặc thù cửa hàng đồ dùng thú cưng (`PetProduct` có loại thú cưng, nhóm sản phẩm, trọng lượng tịnh, hạn sử dụng, mã SKU, trạng thái kinh doanh).
- Lưu trữ bền vững trên **MySQL** thông qua **JPA / Hibernate** và **MySQL JDBC**.
- Giao diện web trực quan bằng **Thymeleaf**, phân quyền chặt chẽ phía máy chủ.

---

## 2. Phạm vi hệ thống, Giả định & Giới hạn

### 2.1 Phạm vi bắt buộc
Hệ thống phải hỗ trợ đầy đủ:
1. Quản lý tài khoản, đăng nhập/đăng xuất và phân quyền giữa **Quản lý cửa hàng** và **Nhân viên bán hàng**.
2. Quản lý danh mục sản phẩm đồ dùng thú cưng (thêm, sửa, ngừng kinh doanh; tìm kiếm theo tên/mã SKU).
3. Theo dõi số lượng tồn kho và ghi nhận lịch sử nhập hàng.
4. Lập giỏ hàng, cập nhật số lượng, tính thành tiền và tổng tiền tự động ở máy chủ.
5. Xác nhận thanh toán (mô phỏng), kiểm tra hạn sử dụng và tồn kho nghiêm ngặt, lưu đơn hàng (giữ nguyên đơn giá tại thời điểm bán) và cập nhật tồn kho an toàn giao dịch.
6. Tra cứu lịch sử đơn hàng theo phân quyền.
7. Lưu trữ dữ liệu bền vững trên MySQL và có dữ liệu mẫu khởi tạo sẵn để demo.

### 2.2 Giả định nghiệp vụ (Đồng bộ Q01)
1. **Quy mô cửa hàng:** Hệ thống phục vụ **một cửa hàng / một điểm bán** duy nhất.
2. **Đơn vị tiền tệ:** Thống nhất dùng **VND, không có số lẻ**, biểu diễn qua kiểu tiền tệ của Salespoint (`javax.money.MonetaryAmount`) để tránh sai số làm tròn.
3. **Hạn sử dụng:** Chỉ bắt buộc với nhóm **Thức ăn (`FOOD`)**; nhóm **Đồ chơi (`TOY`)** và **Phụ kiện (`ACCESSORY`)** được để trống (`null`). Hạn sử dụng gắn trực tiếp theo từng sản phẩm (không quản lý theo lô hàng).
4. **Sản phẩm hết hạn:** Không cho phép thêm vào giỏ hàng và không cho phép chốt đơn đối với sản phẩm đã quá hạn sử dụng (`BR-03`).
5. **Ý nghĩa trọng lượng:** `weightGrams` là **khối lượng tịnh của một gói hàng (gram)** — là thuộc tính mô tả sản phẩm, không phải số lượng bán (`Quantity`).
6. **Loại thú cưng:** Danh sách cố định gồm: `DOG` (Chó), `CAT` (Mèo), `BIRD` (Chim), `FISH` (Cá), `SMALL_PET` (Thú nhỏ), `ALL` (Dùng chung/Khác).
7. **Sản phẩm đã có trong đơn hàng:** Khi ngừng bán chỉ chuyển trạng thái ngừng kinh doanh (`active = false`), **không xóa vật lý** để bảo toàn lịch sử đơn hàng (`FR-04`, `BR-08`).
8. **Phương thức thanh toán:** Thanh toán mô phỏng gồm 3 hình thức: **Tiền mặt (`CASH`)**, **Chuyển khoản (`BANK_TRANSFER`)**, **Thẻ (`CARD`)**; chỉ ghi nhận phương thức, không kết nối cổng thanh toán thật.
9. **Phạm vi xem đơn của nhân viên:** Nhân viên chỉ xem được các đơn hàng do chính mình tạo; Quản lý xem được toàn bộ đơn hàng (`BR-10`).
10. **Thuế & Giảm giá:** Giá bán đã bao gồm thuế; không áp dụng giảm giá trong phạm vi bắt buộc.
11. **Phân quyền bán hàng:** Chỉ vai trò **Nhân viên bán hàng (`ROLE_STAFF`)** thực hiện nghiệp vụ lập giỏ hàng và bán hàng tại quầy (`FR-07 → FR-09`). **Quản lý (`ROLE_MANAGER`)** tập trung quản trị sản phẩm, nhập kho và tra cứu toàn bộ đơn hàng.
12. **Dữ liệu mẫu & Lưu trữ:** Dữ liệu lưu bền vững trên MySQL cục bộ (`petshop_salespoint`); có `DataInitializer` nạp sẵn tài khoản và sản phẩm mẫu khi cơ sở dữ liệu trống.

### 2.3 Giới hạn phạm vi (Ngoài phạm vi đồ án)
- Không tích hợp hệ thống kế toán tổng hợp đầy đủ.
- Không quản lý nhà cung cấp, đặt hàng nhập kho từ nhà cung cấp hay vận chuyển giao hàng.
- Không đồng bộ dữ liệu với hệ thống bên ngoài hoặc quản lý đa chi nhánh.
- Không xây dựng ứng dụng di động riêng, kiến trúc microservices hay kết nối cổng thanh toán thật.

---

## 3. Tác nhân và Phân quyền

| Tác nhân | Role trong Salespoint | Trách nhiệm chính |
| :--- | :--- | :--- |
| **Quản lý cửa hàng** | `ROLE_MANAGER` | Quản lý danh mục sản phẩm (thêm, sửa, ngừng kinh doanh), xem và nhập tồn kho (ghi nhận phiếu nhập), xem toàn bộ lịch sử đơn hàng của cửa hàng. |
| **Nhân viên bán hàng** | `ROLE_STAFF` | Tra cứu sản phẩm, xem tồn kho hiện tại, lập giỏ hàng, thực hiện bán hàng tại quầy, tra cứu lịch sử đơn hàng do chính mình tạo. |

> **Nguyên tắc bảo mật:** Phân quyền được kiểm tra ở tầng Controller/Service bằng Spring Security (`@PreAuthorize("hasRole('MANAGER')")`, `@PreAuthorize("hasRole('STAFF')")`, `@PreAuthorize("hasAnyRole('STAFF', 'MANAGER')")`). Giao diện Thymeleaf dùng `sec:authorize` chỉ để ẩn/hiện menu phù hợp, **không thay thế** kiểm tra phía máy chủ.

---

## 4. Yêu cầu chức năng (Functional Requirements)

### 4.1 Yêu cầu bắt buộc (FR-01 đến FR-12)

| Mã | Tên chức năng | Mô tả chi tiết (gắn với đề tài 11) | Tác nhân được phép | Thành phần Salespoint |
| :--- | :--- | :--- | :--- | :--- |
| **FR-01** | Đăng nhập và đăng xuất | Người dùng đăng nhập bằng tên đăng nhập và mật khẩu; đăng xuất an toàn và hủy phiên làm việc. | `MANAGER`, `STAFF` | `UserAccount` |
| **FR-02** | Phân quyền | Phân biệt `MANAGER` và `STAFF`. Kiểm tra quyền bắt buộc ở phía máy chủ; trả về HTTP 403 khi truy cập trái phép. | Hệ thống | `Role`, Spring Security |
| **FR-03** | Xem và tìm kiếm sản phẩm | Xem danh sách sản phẩm đồ dùng thú cưng (mã SKU, tên, nhóm hàng, loại thú cưng, trọng lượng tịnh, hạn sử dụng, giá bán, tồn kho, trạng thái). Tìm kiếm theo tên hoặc mã SKU. | `MANAGER`, `STAFF` | `Catalog` |
| **FR-04** | Quản lý thông tin sản phẩm | Thêm mới, cập nhật thông tin sản phẩm (mã SKU duy nhất, tên, giá bán > 0, nhóm `FOOD/TOY/ACCESSORY`, loại thú cưng, trọng lượng, hạn sử dụng), **ngừng kinh doanh** (`active = false`) và **mở bán lại** (`active = true`) khi cần. Không xóa cứng sản phẩm đã có trong đơn hàng. | `MANAGER` | `Catalog` |
| **FR-05** | Xem tồn kho | Hiển thị số lượng tồn kho hiện tại của từng sản phẩm. | `MANAGER`, `STAFF` | `UniqueInventory` |
| **FR-06** | Nhập thêm hàng | Quản lý ghi nhận số lượng nhập kho (số nguyên dương) kèm ghi chú/lô nhập. Hệ thống cộng dồn vào `UniqueInventory` và lưu phiếu nhập (`StockReceipt`) để tra cứu lại. | `MANAGER` | `UniqueInventory` |
| **FR-07** | Tạo và cập nhật giỏ hàng | Nhân viên tạo giỏ hàng, thêm sản phẩm đang kinh doanh và còn hạn sử dụng vào giỏ, tăng/giảm số lượng, xóa từng dòng hoặc làm trống giỏ hàng. | `STAFF` | `Cart` |
| **FR-08** | Tính tiền | Tự động tính thành tiền từng dòng (`đơn giá × số lượng`) và tổng tiền giỏ hàng ở phía máy chủ dựa trên giá trong CSDL. | `STAFF` | `Cart`, `MonetaryAmount` |
| **FR-09** | Xác nhận bán hàng | Chọn phương thức thanh toán mô phỏng (Tiền mặt / Chuyển khoản / Thẻ) và xác nhận. Hệ thống kiểm tra trạng thái kinh doanh, hạn sử dụng và tồn kho trước khi hoàn tất. | `STAFF` | `OrderManagement` |
| **FR-10** | Lưu đơn hàng | Khi giao dịch hợp lệ, tạo và lưu `Order` kèm các `OrderLine` (lưu cố định tên sản phẩm, số lượng và đơn giá tại thời điểm bán), trạng thái `COMPLETED`, người thực hiện và thời gian giao dịch. | Hệ thống | `Order`, `OrderLine` |
| **FR-11** | Cập nhật tồn kho | Giảm số lượng tồn kho tương ứng trong cùng transaction khi đơn hàng hoàn tất thành công. Tuyệt đối **không giảm tồn kho** nếu giao dịch thất bại hoặc chưa hoàn tất. | Hệ thống | `UniqueInventory` |
| **FR-12** | Tra cứu lịch sử đơn hàng | Xem danh sách và chi tiết đơn hàng đã bán (mã đơn, ngày bán, nhân viên bán, phương thức thanh toán, chi tiết dòng hàng, tổng tiền). `MANAGER` xem toàn bộ; `STAFF` chỉ xem đơn hàng do mình tạo. | `MANAGER` (tất cả), `STAFF` (đơn của mình) | `OrderManagement` |

### 4.2 Yêu cầu mở rộng (Triển khai sau khi hoàn thiện MVP FR-01 → FR-12)

| Mã | Tên chức năng | Mô tả chi tiết |
| :--- | :--- | :--- |
| **EX-04** *(Ưu tiên theo đề tài 11)* | Lọc sản phẩm theo loại thú cưng & thuộc tính | Lọc danh mục theo **Loại thú cưng** (`Chó`, `Mèo`, `Chim`, `Cá`, `Thú nhỏ`, `Dùng chung`) và **Nhóm sản phẩm** (`Thức ăn`, `Đồ chơi`, `Phụ kiện`), kết hợp tìm kiếm theo từ khóa. |
| **EX-07** | In hoặc xuất hóa đơn đơn giản | TV3 phụ trách. Từ chi tiết đơn đã hoàn tất, người dùng mở hộp thoại in của trình duyệt để in hoặc lưu PDF. |

---

## 5. Quy tắc nghiệp vụ (Business Rules — Đồng bộ Q01)

| Mã | Quy tắc nghiệp vụ | Salespoint đảm nhiệm | Nhóm tự xây dựng | Mã kiểm thử |
| :--- | :--- | :--- | :--- | :---: |
| **BR-01** | Số lượng sản phẩm trong giỏ hàng và số lượng nhập kho phải là số nguyên dương (`> 0`). | `Quantity` kiểm tra giá trị không âm. | Validate ở DTO & Service (`@Positive`, `quantity > 0`), từ chối giá trị `<= 0`. | `T-02` |
| **BR-02** | Giỏ hàng không được chứa sản phẩm đã ngừng kinh doanh (`active = false`). | Không có sẵn cờ ngừng bán. | Kiểm tra `product.isActive()` khi thêm vào giỏ và lúc chốt đơn. | `T-03` |
| **BR-03** | Không bán sản phẩm đã hết hạn sử dụng (đối với nhóm `FOOD`). | Không có sẵn trường hạn sử dụng. | Kiểm tra `expiryDate` ở dịch vụ giỏ hàng và dịch vụ chốt đơn. | `T-04` |
| **BR-04** | Tổng tiền đơn hàng luôn tính lại ở máy chủ từ giá trong CSDL, không tin giá do giao diện gửi lên. | `Cart.getTotal()`, `Order.getTotal()`, `MonetaryAmount`. | Không nhận `totalPrice` từ client; tính lại hoàn toàn phía server. | `T-01` |
| **BR-05** | Kiểm tra tồn kho trước khi hoàn tất bán hàng. | `UniqueInventory.findByProduct()` trả về tồn kho hiện tại. | Viết `InventoryService.validateStockForCart()` kiểm tra toàn bộ giỏ hàng trước khi chốt đơn. | `T-05` |
| **BR-06** | Tồn kho không đủ thì từ chối toàn bộ giao dịch và thông báo rõ sản phẩm nào thiếu, số lượng còn lại. | Không có thông báo chi tiết theo từng dòng. | Ném `InsufficientStockException` kèm tên sản phẩm & số tồn còn lại; giữ nguyên giỏ hàng. | `T-05` |
| **BR-07** | Chỉ cập nhật (trừ) tồn kho khi giao dịch hoàn tất thành công; lỗi giữa chừng phải rollback. | `OrderManagement.completeOrder()` kết hợp trừ kho. | Đặt toàn bộ luồng `CheckoutService.checkout()` trong `@Transactional`. | `T-06`, `T-07` |
| **BR-08** | Đơn hàng đã ghi nhận phải giữ nguyên tên và đơn giá tại thời điểm bán (kể cả khi sau này đổi giá hoặc ngừng bán). | `OrderLine` tự động snapshot tên và giá tại thời điểm tạo đơn. | Cấm xóa vật lý `PetProduct` đã phát sinh giao dịch (chỉ chuyển `active = false`). | `T-08` |
| **BR-09** | Quản lý sản phẩm và nhập hàng chỉ dành cho `ROLE_MANAGER`; bán hàng dành cho `ROLE_STAFF`. | `UserAccount`, `Role`. | Cấu hình `SecurityFilterChain` và gắn `@PreAuthorize` trên Controller/Service. | `T-09` |
| **BR-10** | Nhân viên chỉ xem được đơn hàng do chính mình tạo; Quản lý xem tất cả. | `OrderManagement.findBy(UserAccount)`. | Kiểm tra vai trò trong `OrderController`/`OrderService` để lọc dữ liệu trả về. | `T-10` |
| **BR-11** | Giá bán phải lớn hơn 0, trọng lượng (nếu có) > 0, và mã SKU không được trùng. | `Catalog` lưu trữ sản phẩm. | Ràng buộc `UNIQUE` trên cột `sku` + validate ở `CatalogService`. | `T-11` |
| **BR-12** | Mỗi lần nhập hàng phải lưu vết lịch sử (sản phẩm, số lượng, người nhập, thời gian, ghi chú). | `UniqueInventory` chỉ lưu số tồn hiện tại. | Tạo entity `StockReceipt` + `StockReceiptRepository` lưu lịch sử nhập kho. | `T-09` |
| **BR-13** | Chỉ in đơn đã hoàn tất trong phạm vi BR-10. In lại hoặc hủy in không thay đổi đơn và tồn kho. | Dùng tên và giá lúc bán theo BR-08. | `OrderService.getVisibleOrder` kiểm tra quyền trước khi hiển thị. Trình duyệt in từ dữ liệu đã hiển thị. | [TC-EX07](tv3work/EX07.md) |

---

## 6. Yêu cầu phi chức năng (Non-Functional Requirements)

| Mã | Nhóm | Yêu cầu chi tiết | Cách kiểm chứng |
| :--- | :--- | :--- | :--- |
| **NFR-01** | Khả năng sử dụng | Giao diện Thymeleaf tiếng Việt rõ ràng, thông báo lỗi/thành công dễ hiểu; nhân viên hoàn thành giao dịch bán hàng trong ≤ 5 thao tác. | Người dùng thử bán được một đơn sau hướng dẫn ngắn. |
| **NFR-02** | Bảo mật mật khẩu | Mật khẩu được băm (BCrypt) thông qua `UserAccountManagement` của Salespoint; không lưu dạng rõ. | Kiểm tra bảng `user_account` trong MySQL thấy mật khẩu đã mã hóa. |
| **NFR-03** | Bảo mật phân quyền | Kiểm tra quyền truy cập ở tầng Controller/Service (`@PreAuthorize`, `HttpSecurity`), không chỉ ẩn nút trên giao diện. | Kiểm thử gọi URL/POST trái quyền trả về HTTP 403. |
| **NFR-04** | Bền vững dữ liệu | Dữ liệu lưu trong MySQL (`petshop_salespoint`), còn nguyên sau khi tắt và khởi động lại ứng dụng. | Tắt/bật lại ứng dụng, đơn hàng và tồn kho vẫn còn. |
| **NFR-05** | Kiến trúc & Bảo trì | Mã nguồn chia package rõ ràng, tách biệt giao diện, nghiệp vụ và dữ liệu. | Cây thư mục khớp với sơ đồ kiến trúc trong báo cáo. |
| **NFR-06** | Khả năng cài đặt | Có `README.md` hướng dẫn cấu hình MySQL, build và chạy bằng Maven trên Java 21. | Người ngoài nhóm chạy được ứng dụng trên máy sạch theo hướng dẫn. |
| **NFR-07** | Khả năng kiểm thử | Có bộ kiểm thử tự động (JUnit 5 + Spring Boot Test + MockMvc) cho các quy tắc nghiệp vụ cốt lõi. | Chạy `mvn test` báo pass toàn bộ test case. |

---

## 7. Mô hình Use Case (Đồng bộ Chương 2.6 Báo cáo)

### 7.1 Danh sách Use Case
| Mã Use Case | Tên Use Case | Tác nhân | Mô tả ngắn |
| :---: | :--- | :--- | :--- |
| **UC-01** | Đăng nhập / Đăng xuất | Quản lý, Nhân viên | Xác thực người dùng và quản lý phiên làm việc |
| **UC-02** | Quản lý danh mục sản phẩm | Quản lý | Xem, tìm kiếm, thêm, cập nhật, ngừng kinh doanh và mở bán lại sản phẩm |
| **UC-03** | Nhập hàng | Quản lý | Ghi nhận phiếu nhập và cập nhật tăng tồn kho |
| **UC-04** | Bán hàng | Nhân viên | Tìm sản phẩm, lập giỏ hàng, tính tiền, thanh toán mô phỏng và trừ tồn kho |
| **UC-05** | Tra cứu đơn hàng | Quản lý, Nhân viên | Xem danh sách và chi tiết lịch sử đơn hàng theo phân quyền |

### 7.2 Sơ đồ Use Case tổng quan (PlantUML)

```plantuml
@startuml UseCaseDiagram
!pragma layout smetana
left to right direction
skinparam packageStyle rectangle
skinparam nodesep 25
skinparam ranksep 95

actor "Người dùng" as User
actor "Quản lý cửa hàng" as Manager
actor "Nhân viên bán hàng" as Staff

User <|-- Manager
User <|-- Staff

rectangle "Hệ thống Quản lý Bán hàng Đồ dùng Thú cưng" {
    usecase "Đăng nhập / Đăng xuất" as UC_Auth
    usecase "Tra cứu lịch sử đơn hàng" as UC_Orders
    usecase "Xem tồn kho và nhập hàng" as UC_Inventory
    usecase "Quản lý danh mục sản phẩm" as UC_Products
    usecase "Bán hàng tại quầy" as UC_Sale

    usecase "In hoặc lưu hóa đơn PDF" as UC_Print
    usecase "Lọc theo loại thú cưng\nvà nhóm hàng" as UC_Filter
    usecase "Kiểm tra tồn kho và hạn sử dụng" as UC_CheckStock
    usecase "Tính tiền tự động tại máy chủ" as UC_Calc
}

User -- UC_Auth
User -- UC_Orders
Manager -- UC_Inventory
Manager -- UC_Products
Staff -- UC_Sale

UC_Orders <.. UC_Print : <<extend>>
UC_Products <.. UC_Filter : <<extend>>
UC_Sale <.. UC_Filter : <<extend>>
UC_Sale ..> UC_CheckStock : <<include>>
UC_Sale ..> UC_Calc : <<include>>
@enduml
```

### 7.3 Đặc tả chi tiết 3 Use Case quan trọng

#### UC-04: Bán hàng (Luồng bán hàng chính — Bắt buộc)
| Thuộc tính | Nội dung |
| :--- | :--- |
| **Tên Use Case** | Bán hàng |
| **Mã Use Case** | `UC-04` |
| **Tác nhân chính** | Nhân viên bán hàng (`ROLE_STAFF`) |
| **Mục tiêu** | Hoàn tất một giao dịch bán hàng hợp lệ, lưu đơn hàng và cập nhật tồn kho. |
| **Tiền điều kiện** | Nhân viên đã đăng nhập; cửa hàng có sản phẩm đang kinh doanh (`active = true`), còn hạn sử dụng và còn tồn kho. |
| **Sự kiện kích hoạt** | Nhân viên mở màn hình bán hàng / danh mục sản phẩm để phục vụ khách. |
| **Luồng sự kiện chính** | 1. Nhân viên tìm kiếm hoặc lọc sản phẩm theo tên, mã SKU, loại thú cưng hoặc nhóm hàng.<br>2. Hệ thống hiển thị danh sách sản phẩm đang bán kèm giá và tồn kho hiện tại.<br>3. Nhân viên chọn sản phẩm, nhập số lượng (`> 0`) và nhấn **Thêm vào giỏ**.<br>4. Hệ thống kiểm tra số lượng hợp lệ, sản phẩm đang kinh doanh và chưa hết hạn, rồi thêm vào `Cart`.<br>5. Nhân viên có thể thêm nhiều sản phẩm, chỉnh số lượng hoặc xóa bớt dòng trong giỏ; hệ thống tự động tính lại thành tiền từng dòng và tổng tiền ở máy chủ.<br>6. Nhân viên chọn phương thức thanh toán mô phỏng (Tiền mặt / Chuyển khoản / Thẻ) và nhấn **Xác nhận thanh toán**.<br>7. Hệ thống kiểm tra lại trạng thái kinh doanh, hạn sử dụng và số lượng tồn kho từng dòng trong `UniqueInventory`.<br>8. Trong cùng `@Transactional`, hệ thống tạo `Order` và `OrderLine` (snapshot tên và đơn giá tại thời điểm bán), đánh dấu `COMPLETED`, trừ tồn kho tương ứng và làm trống giỏ hàng.<br>9. Hệ thống hiển thị kết quả giao dịch thành công gồm mã đơn và tổng tiền. |
| **Luồng thay thế và ngoại lệ** | **4a.** Số lượng không phải số nguyên dương (`<= 0`): hệ thống báo lỗi, không thêm vào giỏ.<br>**4b.** Sản phẩm đã ngừng kinh doanh hoặc thức ăn đã hết hạn sử dụng: hệ thống báo lỗi, không thêm vào giỏ.<br>**7a.** Tồn kho không đủ cho bất kỳ dòng nào: hệ thống từ chối toàn bộ giao dịch, nêu rõ tên sản phẩm và số lượng còn lại, giữ nguyên giỏ hàng.<br>**7b.** Dữ liệu giá gửi từ giao diện khác CSDL: hệ thống bỏ qua và luôn dùng giá trong CSDL.<br>**8a.** Lỗi hệ thống giữa chừng: transaction rollback, không tạo đơn hàng, không thay đổi tồn kho. |
| **Hậu điều kiện** | Thành công: Đơn hàng lưu bền vững trong MySQL với giá tại thời điểm bán, tồn kho giảm đúng số lượng đã bán. Thất bại: Không có đơn mới, tồn kho không đổi. |

#### UC-03: Nhập hàng (Luồng quản lý tồn kho)
| Thuộc tính | Nội dung |
| :--- | :--- |
| **Tên Use Case** | Nhập hàng |
| **Mã Use Case** | `UC-03` |
| **Tác nhân chính** | Quản lý cửa hàng (`ROLE_MANAGER`) |
| **Mục tiêu** | Tăng số lượng tồn kho sản phẩm và lưu vết phiếu nhập hàng. |
| **Tiền điều kiện** | Quản lý đã đăng nhập; sản phẩm đã tồn tại trong danh mục `PetProduct`. |
| **Sự kiện kích hoạt** | Quản lý mở trang **Quản lý tồn kho** và chọn nhập thêm hàng cho một sản phẩm. |
| **Luồng sự kiện chính** | 1. Quản lý xem danh sách sản phẩm kèm số lượng tồn kho hiện tại.<br>2. Quản lý chọn sản phẩm, nhập số lượng nhập thêm (`> 0`) và ghi chú lô nhập.<br>3. Hệ thống kiểm tra quyền `ROLE_MANAGER` ở máy chủ và kiểm tra số lượng là số nguyên dương.<br>4. Trong cùng `@Transactional`, hệ thống cộng thêm số lượng vào `UniqueInventoryItem` và lưu bản ghi `StockReceipt` (sản phẩm, số lượng nhập, người nhập, thời điểm nhập, ghi chú).<br>5. Hệ thống thông báo nhập kho thành công và hiển thị tồn kho mới cùng lịch sử nhập hàng. |
| **Luồng thay thế và ngoại lệ** | **3a.** Số lượng nhập `<= 0` hoặc không hợp lệ: hệ thống báo lỗi và không cập nhật tồn kho.<br>**3b.** Tài khoản `STAFF` gửi request nhập hàng trực tiếp: máy chủ từ chối với HTTP `403 Forbidden`.<br>**4a.** Lỗi khi lưu CSDL: transaction rollback cả phiếu nhập lẫn tồn kho. |
| **Hậu điều kiện** | Thành công: Tồn kho tăng đúng số lượng nhập và có 1 bản ghi `StockReceipt` mới. Thất bại: Tồn kho và lịch sử không đổi. |

#### UC-02: Quản lý danh mục sản phẩm
| Thuộc tính | Nội dung |
| :--- | :--- |
| **Tên Use Case** | Quản lý danh mục sản phẩm |
| **Mã Use Case** | `UC-02` |
| **Tác nhân chính** | Quản lý cửa hàng (`ROLE_MANAGER`) |
| **Mục tiêu** | Thêm mới, cập nhật thông tin sản phẩm đồ dùng thú cưng, ngừng kinh doanh (không xóa mất lịch sử) hoặc mở bán lại sản phẩm khi cần. |
| **Tiền điều kiện** | Quản lý đã đăng nhập với vai trò `ROLE_MANAGER`. |
| **Sự kiện kích hoạt** | Quản lý truy cập trang **Quản lý sản phẩm**. |
| **Luồng sự kiện chính** | 1. Hệ thống hiển thị toàn bộ danh mục sản phẩm (cả đang bán và ngừng kinh doanh); hỗ trợ tìm kiếm theo tên/SKU và lọc theo loại thú cưng, nhóm hàng (`EX-04`).<br>2. Quản lý chọn **Thêm sản phẩm** (hoặc **Sửa** trên một sản phẩm có sẵn).<br>3. Quản lý nhập/cập nhật: mã SKU, tên sản phẩm, giá bán (`> 0`), nhóm hàng (`FOOD/TOY/ACCESSORY`), loại thú cưng, trọng lượng tịnh (gram), hạn sử dụng (bắt buộc với `FOOD`).<br>4. Hệ thống kiểm tra quyền `ROLE_MANAGER`, kiểm tra SKU không trùng và giá bán/trọng lượng hợp lệ.<br>5. Hệ thống lưu `PetProduct` (và khởi tạo `UniqueInventoryItem` với tồn kho `0` nếu là sản phẩm mới).<br>6. Nếu muốn ngừng bán một sản phẩm đang bán, quản lý chọn **Ngừng bán** và xác nhận → hệ thống gọi `discontinue()` chuyển `active = false`.<br>7. Nếu muốn kinh doanh trở lại một sản phẩm đang ngừng bán, quản lý chọn **Bán lại** và xác nhận → hệ thống gọi `reactivate()` chuyển `active = true` và gỡ nhãn ngừng bán. |
| **Luồng thay thế và ngoại lệ** | **4a.** Mã SKU bị trùng hoặc giá bán `<= 0`: hệ thống báo lỗi validation và không lưu.<br>**4b.** Nhóm `FOOD` nhưng để trống hạn sử dụng: hệ thống yêu cầu nhập hạn sử dụng.<br>**4c.** Tài khoản `STAFF` cố truy cập chức năng thêm/sửa/ngừng bán/bán lại: máy chủ trả về HTTP `403 Forbidden`. |
| **Hậu điều kiện** | Danh mục sản phẩm được cập nhật chính xác; sản phẩm ngừng kinh doanh vẫn giữ nguyên dữ liệu để phục vụ tra cứu đơn hàng cũ và có thể mở bán lại khi cần. |

---

### 7.4 EX-07 — In hóa đơn (mở rộng UC-05)

Quản lý mở được mọi đơn đã hoàn tất. Nhân viên chỉ mở được đơn mình bán. Khi chọn **In hóa đơn / Lưu PDF**, người dùng chọn máy in hoặc đích lưu PDF trong trình duyệt. Bản in gồm tên cửa hàng, mã đơn, thời gian, nhân viên, hình thức thanh toán, tên hàng, đơn giá lúc bán, số lượng, thành tiền và tổng cộng.

Người dùng có thể hủy hoặc in lại. Đơn không tồn tại hoặc chưa hoàn tất trả về 404. Nhân viên truy cập đơn đã hoàn tất của người khác nhận 403. Xem [sơ đồ tuần tự và minh chứng](tv3work/EX07.md).

## 8. Tiêu chí nghiệm thu
1. Chạy được ổn định trên Java 21 + MySQL theo đúng hướng dẫn trong `README.md`.
2. Có sẵn dữ liệu mẫu gồm ít nhất 2 tài khoản (`manager` / `staff`) và 8–12 sản phẩm đồ dùng thú cưng đa dạng (thức ăn chó/mèo, đồ chơi, phụ kiện) kèm tồn kho ban đầu.
3. Thực hiện thành công luồng bán hàng (bằng tài khoản `staff`), lưu đơn hàng vào MySQL, khởi động lại ứng dụng vẫn tra cứu được đơn hàng và tồn kho sau bán.
4. Thử bán vượt quá tồn kho hoặc sản phẩm hết hạn/ngừng bán → hệ thống từ chối rõ ràng và tồn kho không bị thay đổi.
5. Kiểm thử tự động pass cho các quy tắc nghiệp vụ cốt lõi (`T-01 → T-11`).

---

## 9. Bộ sơ đồ Phân tích & Thiết kế UML (PlantUML)

### 9.1 Analysis Class Diagram (Chương 3.2)

```plantuml
@startuml AnalysisClassDiagram
skinparam classAttributeIconSize 0

enum ProductCategory {
    FOOD
    TOY
    ACCESSORY
}

enum PetType {
    DOG
    CAT
    BIRD
    FISH
    SMALL_PET
    ALL
}

enum OrderStatus {
    OPEN
    PAID
    COMPLETED
    CANCELLED
}

enum PaymentType {
    CASH
    BANK_TRANSFER
    CARD
}

class UserAccount {
    +username : String
    +role : String
    +enabled : boolean
}

class PetProduct {
    +sku : String
    +name : String
    +price : MonetaryAmount
    +category : ProductCategory
    +petType : PetType
    +weightGrams : Integer
    +expiryDate : LocalDate
    +active : boolean
    +isExpired(today : LocalDate) : boolean
}

class InventoryItem {
    +quantity : Quantity
    +increase(qty : int) : void
    +decrease(qty : int) : void
}

class StockReceipt {
    +quantityAdded : int
    +createdAt : LocalDateTime
    +note : String
}

class Cart {
    +getTotal() : MonetaryAmount
    +addOrUpdateItem(product : PetProduct, qty : int) : void
    +clear() : void
}

class CartItem {
    +quantity : Quantity
    +getSubtotal() : MonetaryAmount
}

class Order {
    +dateCreated : LocalDateTime
    +status : OrderStatus
    +paymentType : PaymentType
    +getTotal() : MonetaryAmount
}

class OrderLine {
    +productName : String
    +unitPrice : MonetaryAmount
    +quantity : Quantity
}

PetProduct "1" -- "1" InventoryItem : tracks >
PetProduct "1" -- "0..*" StockReceipt : restocked by >
UserAccount "1" -- "0..*" StockReceipt : records >

Cart "1" *-- "0..*" CartItem : contains >
CartItem "0..*" --> "1" PetProduct : refers to >

UserAccount "1" -- "0..*" Order : places >
Order "1" *-- "1..*" OrderLine : consists of >
OrderLine "0..*" --> "1" PetProduct : snapshot of >

PetProduct --> ProductCategory
PetProduct --> PetType
Order --> OrderStatus
Order --> PaymentType
@enduml
```

### 9.2 Sequence Diagram — Luồng bán hàng chính (`UC-04`)

```plantuml
@startuml Sequence_Sale_Flow
autonumber
actor "Nhân viên\n(ROLE_STAFF)" as Staff
participant "CartController" as Ctrl
participant "CheckoutService\n<<Facade>>" as CS
participant "InventoryService" as IS
participant "UniqueInventory\n<<Salespoint>>" as Inv
participant "PaymentStrategy\n<<Strategy>>" as PS
participant "OrderManagement\n<<Salespoint>>" as OM

Staff -> Ctrl : POST /cart/checkout (paymentType)
activate Ctrl

Ctrl -> CS : checkout(cart, userAccount, paymentType)
activate CS

alt Giỏ hàng rỗng hoặc có sản phẩm ngừng bán / hết hạn
    CS --> Ctrl : throw IllegalStateException
    Ctrl --> Staff : Hiển thị thông báo lỗi (giữ nguyên giỏ)
else Giỏ hàng hợp lệ về trạng thái sản phẩm
    CS -> IS : validateStockForCart(cart)
    activate IS
    loop Với mỗi CartItem trong Cart
        IS -> Inv : findByProduct(product)
        activate Inv
        Inv --> IS : Optional<UniqueInventoryItem>
        deactivate Inv
    end

    alt Tồn kho không đủ (requested > available)
        IS --> CS : throw InsufficientStockException
        deactivate IS
        CS --> Ctrl : Exception (Rollback, không tạo đơn, không trừ kho)
        Ctrl --> Staff : Thông báo sản phẩm thiếu & số tồn còn lại
    else Đủ tồn kho cho toàn bộ giỏ hàng
        IS --> CS : Hợp lệ
        deactivate IS

        CS -> PS : createPaymentMethod()
        activate PS
        PS --> CS : PaymentMethod
        deactivate PS

        CS -> OM : save(new Order(userAccount, paymentMethod))
        activate OM
        note right of CS : Chuyển CartItem -> OrderLine\n(lưu snapshot giá tại thời điểm bán)
        CS -> OM : payOrder(order)
        CS -> OM : completeOrder(order)
        OM -> Inv : Trừ số lượng tồn kho tương ứng
        OM --> CS : Order (COMPLETED)
        deactivate OM

        CS -> CS : cart.clear()
        CS --> Ctrl : Order đã hoàn tất
        deactivate CS
        Ctrl --> Staff : Redirect /orders/{id} (Hiển thị hóa đơn)
    end
end
deactivate Ctrl
@enduml
```

### 9.3 Sequence Diagram — Luồng quản lý: Nhập thêm hàng (`UC-03`)

```plantuml
@startuml Sequence_Restock_Flow
autonumber
actor "Quản lý\n(ROLE_MANAGER)" as Manager
participant "Spring Security\n(@PreAuthorize)" as Sec
participant "InventoryController" as Ctrl
participant "InventoryService" as IS
participant "UniqueInventory\n<<Salespoint>>" as Inv
participant "StockReceiptRepository" as Repo

Manager -> Sec : POST /inventory/restock (productId, qty, note)
activate Sec

alt Không có quyền ROLE_MANAGER
    Sec --> Manager : HTTP 403 Forbidden
else Có quyền ROLE_MANAGER
    Sec -> Ctrl : restock(productId, qty, note, userAccount)
    deactivate Sec
    activate Ctrl

    Ctrl -> IS : restock(productId, qty, note, userAccount)
    activate IS

    alt qty <= 0 hoặc không tìm thấy sản phẩm
        IS --> Ctrl : throw IllegalArgumentException
        Ctrl --> Manager : Thông báo lỗi số lượng không hợp lệ
    else Hợp lệ (@Transactional)
        IS -> Inv : findByProductIdentifier(productId)
        activate Inv
        Inv --> IS : UniqueInventoryItem
        IS -> Inv : save(item.increaseQuantity(Quantity.of(qty)))
        deactivate Inv

        IS -> Repo : save(new StockReceipt(...))
        activate Repo
        Repo --> IS : StockReceipt
        deactivate Repo

        IS --> Ctrl : StockReceipt đã lưu
        deactivate IS
        Ctrl --> Manager : Redirect /inventory (Thông báo nhập kho thành công)
    end
    deactivate Ctrl
end
@enduml
```

### 9.4 State Machine Diagram — Vòng đời Đơn hàng (`Order`)

```plantuml
@startuml OrderStateMachine
[*] --> OPEN : Tạo đơn hàng từ Cart

OPEN --> PAID : payOrder()\n[Thanh toán mô phỏng hợp lệ]
OPEN --> CANCELLED : Hủy / Lỗi kiểm tra\n[Tồn kho không đủ hoặc hết hạn]

PAID --> COMPLETED : completeOrder()\n[Trừ tồn kho thành công]
PAID --> CANCELLED : Lỗi xử lý\n[Rollback giao dịch]

COMPLETED --> [*]
CANCELLED --> [*]
@enduml
```

### 9.5 Design Class Diagram (Chương 4.3)

```plantuml
@startuml DesignClassDiagram
skinparam classAttributeIconSize 0

package "Salespoint Framework <<External>>" #F8FAFC {
    abstract class Product <<Salespoint>> {
        +getId() : ProductIdentifier
        +getName() : String
        +getPrice() : MonetaryAmount
    }
    interface "Catalog<T>" as Catalog <<Salespoint>> {
        +save(entity : T) : T
        +findAll() : Streamable<T>
    }
    interface "UniqueInventory<T>" as UniqueInventory <<Salespoint>> {
        +findByProduct(product : Product) : Optional<T>
        +findByProductIdentifier(id : ProductIdentifier) : Optional<T>
    }
    interface "OrderManagement<T>" as OrderManagement <<Salespoint>> {
        +save(order : T) : T
        +payOrder(order : T) : boolean
        +completeOrder(order : T) : void
        +findBy(user : UserAccount) : Streamable<T>
    }
    class UniqueInventoryItem <<Salespoint>>
    class Order <<Salespoint>>
    class Cart <<Salespoint>>
    class UserAccount <<Salespoint>>
    interface PaymentMethod <<Salespoint>>
}

package "Pet Shop Application (Nhóm phát triển)" {
    class PetProduct {
        -sku : String
        -productCategory : ProductCategory
        -petType : PetType
        -weightGrams : Integer
        -expiryDate : LocalDate
        -active : boolean
        +isExpired(today : LocalDate) : boolean
        +isSellable(today : LocalDate) : boolean
        +discontinue() : void
        +reactivate() : void
    }

    interface PetProductCatalog {
        +findByActiveTrue() : List<PetProduct>
        +findBySkuIgnoreCase(sku : String) : Optional<PetProduct>
        +findForStockUpdate(id : ProductIdentifier) : Optional<PetProduct>
    }

    class StockReceipt {
        -id : Long
        -productId : String
        -productSku : String
        -productName : String
        -quantityAdded : int
        -performedBy : String
        -createdAt : LocalDateTime
        -note : String
    }

    interface StockReceiptRepository {
        +findByProductIdOrderByCreatedAtDesc(productId : String) : List<StockReceipt>
    }

    class InventoryService {
        +getAvailableQuantity(product : PetProduct) : Quantity
        +validateStockForCart(cart : Cart) : void
        +restock(productId : ProductIdentifier, qty : int, note : String, user : UserAccount) : StockReceipt
    }

    class InsufficientStockException {
        -productName : String
        -available : int
        -requested : int
    }

    interface PaymentStrategy {
        +supports(type : PaymentType) : boolean
        +createPaymentMethod() : PaymentMethod
    }

    class CashPaymentStrategy {
        +supports(type : PaymentType) : boolean
        +createPaymentMethod() : PaymentMethod
    }

    class BankTransferPaymentStrategy {
        +supports(type : PaymentType) : boolean
        +createPaymentMethod() : PaymentMethod
    }

    class CardPaymentStrategy {
        +supports(type : PaymentType) : boolean
        +createPaymentMethod() : PaymentMethod
    }

    class CheckoutService {
        -strategies : List<PaymentStrategy>
        +checkout(cart : Cart, user : UserAccount, paymentType : PaymentType) : Order
    }

    class CartController {
        +addToCart(productId : ProductIdentifier, qty : int, cart : Cart) : String
        +checkout(paymentType : PaymentType, cart : Cart, user : UserAccount) : String
    }
}

Product <|-- PetProduct
Catalog <|-- PetProductCatalog

PaymentStrategy <|.. CashPaymentStrategy
PaymentStrategy <|.. BankTransferPaymentStrategy
PaymentStrategy <|.. CardPaymentStrategy

CheckoutService o-- "1..*" PaymentStrategy : selects
CheckoutService --> InventoryService : validates stock
CheckoutService --> OrderManagement : manages
InventoryService --> UniqueInventory : uses
InventoryService --> StockReceiptRepository : persists

PetProductCatalog ..> PetProduct : manages
StockReceiptRepository ..> StockReceipt : manages
UniqueInventory ..> UniqueInventoryItem : manages
OrderManagement ..> Order : manages
PaymentStrategy ..> PaymentMethod : creates
CheckoutService ..> Cart : reads & clears
CheckoutService ..> UserAccount : associates
CheckoutService ..> InsufficientStockException : throws
CartController ..> CheckoutService : invokes
@enduml
```

### 9.6 Component & Deployment Architecture Diagram (Chương 4.1 & 4.2)

```plantuml
@startuml ComponentDiagram
skinparam componentStyle uml2

actor "Người dùng\n(Trình duyệt Web)" as Browser

node "Application Server (Spring Boot Embedded Tomcat :8080)" {
    package "Presentation Layer" {
        [Thymeleaf Views\n(HTML + CSS)] as Views
        [Spring MVC Controllers] as Controllers
        [Spring Security\n(@PreAuthorize)] as Security
    }

    package "Business / Service Layer" {
        [CatalogService]
        [InventoryService]
        [CheckoutService (Facade)]
        [PaymentStrategy]
    }

    package "Salespoint Framework Core (10.0.0)" {
        [Catalog Module]
        [Inventory Module]
        [Orders & Payment Module]
        [UserAccount Module]
    }

    package "Persistence Layer" {
        [Spring Data JPA &\nHibernate ORM] as JPA
    }
}

database "MySQL 8 Server\n(petshop_salespoint)" as MySQL

Browser <--> Views : HTTP / HTML
Views --> Controllers
Controllers --> Security : kiểm tra quyền
Controllers --> [CatalogService]
Controllers --> [InventoryService]
Controllers --> [CheckoutService (Facade)]

[CheckoutService (Facade)] --> [InventoryService]
[CheckoutService (Facade)] --> [PaymentStrategy]
[CheckoutService (Facade)] --> [Orders & Payment Module]
[CatalogService] --> [Catalog Module]
[InventoryService] --> [Inventory Module]
Security --> [UserAccount Module]

[Catalog Module] --> JPA
[Inventory Module] --> JPA
[Orders & Payment Module] --> JPA
[UserAccount Module] --> JPA
[InventoryService] --> JPA : StockReceipt

JPA <--> MySQL : JDBC (MySQL Connector/J)
@enduml
```

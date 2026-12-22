# Rà soát thiết kế tài khoản, phân quyền và bán hàng

**Đề tài 11 · Cửa hàng đồ dùng thú cưng**

[PDF bốn trang](SO_DO_BAO_CAO.pdf) · [Phân tích và thiết kế chi tiết](TV3_PHAN_TICH_VA_THIET_KE.md)

## 1. Chọn hình cho báo cáo

Dùng ảnh PNG để chèn vào Word. Mỗi ảnh có một tệp PlantUML để chỉnh sửa. PDF sắp theo thứ tự các mục trong mẫu báo cáo.

| Mục | Tên hình đề xuất | Ảnh | Nguồn |
|---|---|---|---|
| 3.4 | Vòng đời đơn hàng tại quầy | [PNG](so-do/01-trang-thai.png) | [PlantUML](so-do/01-trang-thai.puml) |
| 4.1–4.2 | Các thành phần của ứng dụng và phụ thuộc vào Salespoint | [PNG](so-do/02-thanh-phan.png) | [PlantUML](so-do/02-thanh-phan.puml) |
| 4.3 | Thiết kế lớp tài khoản, thanh toán và đơn hàng | [PNG](so-do/03-lop-thiet-ke.png) | [PlantUML](so-do/03-lop-thiet-ke.puml) |
| 4.6 | Mô hình dữ liệu logic của cửa hàng | [PNG](so-do/04-du-lieu.png) | [PlantUML](so-do/04-du-lieu.puml) |

Các sơ đồ mô tả thiết kế dự kiến. Các lớp do nhóm đề xuất cần được đối chiếu lại với mã nguồn sau khi lập trình. Sơ đồ lớp tập trung vào tài khoản và đơn hàng để ghép vào sơ đồ lớp chung của nhóm.

## 2. Kết quả rà soát từng sơ đồ

### 2.1. Vòng đời đơn hàng

![Vòng đời đơn hàng](so-do/01-trang-thai.png)

Một giỏ hàng chưa tạo ra đơn. Khi nhân viên xác nhận bán, hệ thống tạo đơn ở trạng thái OPEN. Phương thức payOrder chuyển đơn sang PAID nếu đáp ứng điều kiện thanh toán. Khi completeOrder thành công và giao dịch được ghi nhận, đơn ở trạng thái COMPLETED.

- Mũi tên từ điểm bắt đầu và mũi tên tới điểm kết thúc không có nhãn. Dấu ngoặc vuông biểu thị điều kiện. Phần sau dấu gạch chéo là hành động nghiệp vụ.
- Điều kiện đủ hàng thể hiện quy tắc bán tại quầy. Trong Salespoint, sự kiện OrderCompleted kích hoạt kiểm tra và cập nhật tồn theo cấu hình mặc định. Nếu bước này thất bại, giao dịch phải hoàn tác.
- CANCELED dành cho thao tác hủy chủ động. Nhóm chưa chọn chức năng hủy đơn nên hình chỉ trình bày luồng bán thành công. Không dùng CANCELLED hoặc biến lỗi thanh toán thành một đơn đã hủy.

### 2.2. Sơ đồ thành phần

![Các thành phần và quan hệ phụ thuộc](so-do/02-thanh-phan.png)

Mỗi khối có ký hiệu thành phần UML. Mũi tên nét đứt đi từ thành phần sử dụng đến thành phần mà nó phụ thuộc. Các khối xanh lục là mô-đun Salespoint. Giao diện, các controller và nghiệp vụ cùng chạy trong ứng dụng Spring Boot.

Hai quan hệ dễ đọc nhầm khi trình bày là quan hệ bảo mật và cập nhật kho. Spring MVC sử dụng cơ chế bảo vệ của Spring Security. Bộ lọc kiểm tra yêu cầu trước khi controller xử lý. Catalog và Inventory phụ thuộc vào loại sự kiện OrderCompleted do Orders định nghĩa. Vì vậy mũi tên phụ thuộc hướng về Orders dù sự kiện do Orders phát ra.

### 2.3. Sơ đồ lớp thiết kế

![Các lớp tài khoản và đơn hàng](so-do/03-lop-thiet-ke.png)

| Quan hệ | Lý do chọn |
|---|---|
| CheckoutService phụ thuộc InventoryService và OrderService | Dịch vụ thanh toán kiểm tra giỏ, nhận các dòng đã kiểm tra rồi yêu cầu tạo đơn. |
| OrderController phụ thuộc OrderService | Cả danh sách và chi tiết đều đi qua nơi kiểm tra quyền xem đơn. |
| CurrentUserService phụ thuộc AuthenticationManagement | Lấy người đang đăng nhập từ phiên ở máy chủ, không nhận mã người bán từ biểu mẫu. |
| CheckoutService và OrderService cùng dùng OrderManagement | OrderService tạo, lưu và truy vấn. CheckoutService điều phối thanh toán và hoàn tất trong cùng giao dịch. |
| Order hợp thành OrderLine | Hình thoi đặc ở phía Order. Một dòng thuộc đúng một đơn. Đơn mới có thể tạm thời có 0 dòng, đơn đã bán phải có ít nhất 1 dòng. |

Order lưu userAccountIdentifier. Đã bỏ đường liên kết trực tiếp dễ khiến người đọc hiểu rằng Order giữ một đối tượng UserAccount. OrderManagement và AuthenticationManagement là giao diện. Các phương thức của OrderManagement trong hình đã được cụ thể hóa theo kiểu Order. ValidatedLine là kiểu dữ liệu nhóm đề xuất để chuyển sản phẩm và số lượng đã kiểm tra.

### 2.4. Sơ đồ dữ liệu logic

![Quan hệ dữ liệu nghiệp vụ](so-do/04-du-lieu.png)

ERD dùng ký hiệu chân quạ. Vòng tròn biểu thị tùy chọn, vạch đứng biểu thị một và chân quạ biểu thị nhiều. Đường nét đứt ở đây chỉ quan hệ truy vết theo mã hoặc tên. Đây là quy ước của bản vẽ, không phải ràng buộc khóa ngoại đã kiểm tra trong MySQL.

| Dữ liệu | Kết quả đối chiếu với Salespoint 10.0.0 |
|---|---|
| Tài khoản và vai trò | UserAccount lưu roles dưới dạng tập giá trị Role qua ElementCollection. Vai trò tài khoản thể hiện tập giá trị này. |
| Sản phẩm và nhãn | Product có tập categories. Nhóm bổ sung SKU, nhóm hàng, loại thú cưng, trọng lượng, hạn dùng và trạng thái kinh doanh. |
| Tồn hiện tại | UniqueInventoryItem liên kết một-một với Product, cột liên kết có tính duy nhất. Một sản phẩm có tối đa một bản ghi tồn theo mô hình nhóm chọn. |
| Đơn hàng và người bán | Order lưu mã tài khoản. Mối liên hệ người bán ở mức nghiệp vụ chưa chứng minh có khóa ngoại trực tiếp. |
| Đơn và dòng đơn | Order khai báo OneToMany với cascade ALL. Không có JoinColumn trên bộ sưu tập này. Cần kiểm tra bảng nối Hibernate sinh ra trước khi coi order_line.order_id trong SQL mẫu là cột thật. |
| Tên và giá lúc bán | OrderLine giữ mã, tên sản phẩm, số lượng và thành tiền dòng. Với số lượng nguyên dương và không giảm giá, lấy thành tiền chia số lượng để hiển thị đơn giá. |
| Phiếu nhập | StockReceipt là phần nhóm dự kiến bổ sung. Theo SQL mẫu, performed_by lưu tên tài khoản lúc nhập. |

## 3. Đối chiếu bốn hình bằng một giao dịch

1. Nhân viên A xác nhận bán 3 gói CAT-01 giá 50.000 đồng/gói khi kho còn 12. CurrentUserService xác định người bán từ phiên.
2. CheckoutService kiểm tra sản phẩm và số lượng. OrderService ghi mã tài khoản A, tên hàng, số lượng 3 và thành tiền 150.000 đồng.
3. CheckoutService gọi payOrder rồi completeOrder. Với cấu hình mặc định, Inventory xử lý sự kiện hoàn tất. Tồn phải còn 9, không được gọi thêm một lần trừ thủ công.
4. A và quản lý mở được đơn. Nhân viên B không xem được đơn của A. Giá mới trong danh mục không thay đổi số tiền 150.000 đồng đã ghi.
5. Nếu A mua tiếp 10 gói, phải từ chối, giữ tồn 9 và không ghi thêm đơn hoàn tất. Đây là tình huống cần kiểm thử khi tích hợp.

## 4. Phạm vi kiểm tra và việc còn lại

- [x] Đối chiếu ký hiệu trạng thái, thành phần, lớp, quan hệ phụ thuộc và bội số theo [UML 2.5.1 của OMG](https://www.omg.org/spec/UML/2.5.1/).
- [x] Đối chiếu mã nguồn thư viện salespoint-framework-10.0.0-sources.jar theo [pom.xml](../../petshopsalepoint/pom.xml) với [SQL thiết kế](../../petshopsalepoint/src/main/resources/db/schema.sql).
- [x] Kết xuất bốn nguồn PlantUML sang PNG và kiểm tra trực quan bố cục bốn trang PDF.
- [ ] Khi triển khai, đối chiếu cột, khóa, bảng nối và cách lưu phương thức thanh toán với DDL thật do Hibernate sinh ra. Order dùng trường paymentMethod có ánh xạ Lob, trong khi SQL mẫu dự kiến VARCHAR.
- [ ] Chạy thử giao dịch thành công và thất bại, kiểm tra quyền xem đơn, đối chiếu lại tên lớp và phương thức của nhóm trước khi chốt báo cáo.

Khi cập nhật [sơ đồ chung](../UML_PLANTUML.md), cần thống nhất cách viết CANCELED, cơ chế cập nhật tồn kho và trách nhiệm lưu đơn của OrderService. Tài liệu chung vẫn được giữ nguyên.

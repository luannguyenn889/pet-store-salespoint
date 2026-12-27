# Phân tích và thiết kế tài khoản, phân quyền và đơn hàng

[Bản rà soát và hướng dẫn đọc sơ đồ](RA_SOAT_THIET_KE.md) · [PDF bốn sơ đồ](SO_DO_BAO_CAO.pdf)

**Đề tài 11 · Quản lý cửa hàng đồ dùng thú cưng**

Phần mở rộng của TV3 được trình bày trong [EX-07 — In hóa đơn, sơ đồ tuần tự và kết quả kiểm thử](EX07.md).

Hệ thống xác định người đang đăng nhập, kiểm tra quyền thao tác và lưu thông tin từng đơn hàng. Ví dụ, khi nhân viên A bán 3 gói thức ăn mèo, hệ thống phải lưu đúng người bán, giá và số lượng. Sau đó A và quản lý xem được đơn, còn nhân viên B không xem được dù biết mã đơn.

| Giai đoạn | Kết quả trong tài liệu | Đưa vào báo cáo |
|---|---|---|
| Giai đoạn 1 · Phân tích yêu cầu | Bảng phân quyền và đặc tả đăng nhập, đăng xuất, tra cứu đơn | 2.2–2.6.3 |
| Giai đoạn 2 · Thiết kế | Vòng đời đơn, kiến trúc, lớp thiết kế, cách lưu đơn, mô hình dữ liệu và phân tích Salespoint | 3.4, 4.1–4.4, 4.6 và chương 5 |

Đây là bản thiết kế để nhóm duyệt trước khi lập trình. Các tên lớp của nhóm, đường dẫn web và cách phối hợp dưới đây là đề xuất. Các kết quả trong ví dụ là kết quả mong đợi, chưa phải kết quả chạy thử.

## 1. Giai đoạn 1 — Phân tích yêu cầu

### 1.1. Bốn chức năng chính

| Chức năng | Khi nào được xem là đạt? |
|---|---|
| FR-01 · Đăng nhập và đăng xuất | Đăng nhập đúng thì vào được hệ thống. Đăng xuất xong không thể dùng lại phiên cũ để mở trang nội bộ. |
| FR-02 · Phân quyền | Máy chủ kiểm tra vai trò khi đọc và ghi dữ liệu, kể cả khi người dùng tự nhập đường dẫn. |
| FR-10 · Lưu đơn hàng | Mỗi giao dịch thành công có một mã đơn, người bán, thời gian, phương thức thanh toán và đầy đủ dòng hàng theo giá lúc bán. |
| FR-12 · Tra cứu lịch sử đơn hàng | Danh sách và trang chi tiết cùng tuân theo quyền xem đơn. Sau khi khởi động lại, người có quyền vẫn tra được đơn cũ. |

Lưu đơn hàng (FR-10) là một bước trong luồng bán hàng (UC-04). Mục 2.5 mô tả cách hệ thống ghi đơn và cập nhật tồn kho trong cùng một giao dịch.

### 1.2. Bảng phân quyền dùng chung

| Thao tác | Quản lý (MANAGER) | Nhân viên (STAFF) |
|---|---|---|
| Đăng nhập, đăng xuất | Có | Có |
| Xem, tìm sản phẩm và xem tồn kho | Có | Có |
| Thêm, sửa, ngừng kinh doanh sản phẩm | Có | Không |
| Nhập hàng và ghi phiếu nhập | Có | Không |
| Tạo giỏ, sửa số lượng, xóa dòng | Không | Có |
| Xác nhận thanh toán mô phỏng | Không | Có |
| Xem danh sách đơn đã bán | Tất cả | Chỉ đơn do mình tạo |
| Xem chi tiết theo mã đơn | Mọi đơn đã bán | Chỉ đơn do mình tạo |

Chỉ người chưa đăng nhập mới cần khởi tạo phiên đăng nhập. Khách chưa đăng nhập mở trang nội bộ sẽ được chuyển về trang đăng nhập. Hệ thống tự ghi đơn và cập nhật kho khi bán thành công. Hai thao tác này không có nút riêng cho người dùng gọi trực tiếp.

### 1.3. UC-01 — Đăng nhập và đăng xuất

| Thuộc tính | Nội dung |
|---|---|
| Tác nhân chính | Quản lý cửa hàng và nhân viên bán hàng |
| Mục tiêu | Vào đúng khu vực làm việc và kết thúc phiên an toàn trên máy dùng chung tại quầy |
| Tiền điều kiện | Khi đăng nhập, người dùng có tài khoản đã cấp. Khi đăng xuất, người dùng đang có phiên hợp lệ. |
| Sự kiện kích hoạt | Người dùng mở trang đăng nhập, mở trang cần xác thực hoặc chọn Đăng xuất. |
| Hậu điều kiện thành công | Đăng nhập tạo phiên gắn đúng tài khoản và quyền. Đăng xuất hủy phiên, bỏ giỏ tạm của phiên và trở về trang đăng nhập. |
| Hậu điều kiện thất bại | Không cấp quyền nếu xác thực thất bại. Đơn đã lưu và tồn kho không thay đổi. |

**Luồng chính khi đăng nhập**

1. Người dùng mở trang đăng nhập, nhập tên tài khoản và mật khẩu.
2. Hệ thống kiểm tra dữ liệu bắt buộc, xác thực thông tin và kiểm tra tài khoản còn được phép hoạt động.
3. Hệ thống thiết lập phiên, lấy vai trò của tài khoản và hiển thị danh mục sản phẩm.
4. Quản lý thấy chức năng quản lý hàng và nhập kho. Nhân viên thấy giỏ hàng và thanh toán. Cả hai có thể mở lịch sử đơn theo quyền.

**Luồng chính khi đăng xuất**

1. Người dùng chọn Đăng xuất trên menu.
2. Hệ thống kết thúc phiên, xóa thông tin xác thực và giỏ tạm gắn với phiên.
3. Hệ thống trở về trang đăng nhập. Mở lại đường dẫn nội bộ phải đăng nhập lại.

| Tình huống thay thế hoặc lỗi | Cách xử lý |
|---|---|
| Đã đăng nhập và mở lại trang đăng nhập | Chuyển đến danh mục sản phẩm. |
| Bỏ trống tên hoặc mật khẩu | Báo trường cần nhập và giữ người dùng ở biểu mẫu. |
| Sai thông tin hoặc tài khoản bị vô hiệu hóa | Báo “Không thể đăng nhập. Vui lòng kiểm tra thông tin tài khoản.” Không tạo phiên đã xác thực. |
| Phiên hết hạn khi đang thao tác | Yêu cầu đăng nhập lại. Không tự gửi lại yêu cầu thanh toán. |
| Đã đăng nhập nhưng mở chức năng không được phép | Trả HTTP 403, không thực hiện thao tác và cho phép trở về danh mục. |

### 1.4. UC-05 — Tra cứu đơn hàng

| Thuộc tính | Nội dung |
|---|---|
| Tác nhân chính | Quản lý cửa hàng và nhân viên bán hàng |
| Mục tiêu | Kiểm tra một giao dịch đã bán, người bán, từng mặt hàng và số tiền khách đã trả |
| Tiền điều kiện | Người dùng đã đăng nhập và có vai trò hợp lệ. Danh sách có thể chưa có đơn nào. |
| Sự kiện kích hoạt | Chọn Lịch sử đơn hàng hoặc mở mã đơn sau khi thanh toán thành công. |
| Hậu điều kiện thành công | Hiển thị đúng các đơn đã hoàn tất thuộc phạm vi được xem. Không thay đổi đơn hay tồn kho. |
| Hậu điều kiện thất bại | Không trả thông tin chi tiết của đơn ngoài quyền truy cập. |

**Luồng chính**

1. Người dùng chọn Lịch sử đơn hàng.
2. Máy chủ lấy tài khoản từ phiên. Với quản lý, hệ thống lấy các đơn hoàn tất của cửa hàng. Với nhân viên, hệ thống chỉ lấy đơn hoàn tất gắn với mã tài khoản đó.
3. Trang danh sách hiển thị mã đơn, thời gian, nhân viên bán, phương thức và tổng tiền, ưu tiên đơn mới nhất.
4. Người dùng chọn một mã đơn. Máy chủ kiểm tra lại quyền xem chính đơn này.
5. Trang chi tiết hiển thị thông tin chung, tên hàng lúc bán, số lượng, đơn giá, thành tiền từng dòng và tổng đơn.

| Tình huống thay thế hoặc lỗi | Cách xử lý |
|---|---|
| Nhân viên mở đơn ngay sau khi thanh toán | Bắt đầu từ bước 4, vẫn kiểm tra quyền. |
| Chưa có đơn thuộc phạm vi được xem | Hiển thị “Chưa có đơn hàng” và danh sách trống. |
| Mã đơn không tồn tại | Trả HTTP 404 và cho phép quay lại danh sách. |
| Nhân viên B mở đường dẫn đến đơn của A | Trả HTTP 403, không hiển thị người bán, sản phẩm hay số tiền. |
| Đơn chưa hoàn tất | Không đưa vào lịch sử bán hàng. Nếu mở trực tiếp, báo không tìm thấy đơn đã bán. |
| Tên, giá hoặc trạng thái kinh doanh đã thay đổi | Hiển thị dữ liệu ghi ở dòng đơn khi bán. Không lấy giá hiện tại để tính lại. |

## 2. Giai đoạn 2 — Thiết kế hệ thống

### 2.1. Các thành phần Salespoint và cách sử dụng

Đã đối chiếu [pom.xml](../../petshopsalepoint/pom.xml) và mã nguồn thư viện Salespoint **10.0.0** trong bộ nhớ đệm Maven của dự án. Dự án dùng Java 21 và Spring Boot 3.3.4.

| Thành phần có sẵn | Cách nhóm sử dụng |
|---|---|
| UserAccountManagement, UserAccount, Role | Tạo tài khoản mẫu bằng create, tra theo tên bằng findByUsername. Khai báo vai trò MANAGER và STAFF. Salespoint chuyển sang quyền ROLE_MANAGER và ROLE_STAFF cho Spring Security. |
| AuthenticationManagement.getCurrentUser() | Lấy tài khoản hiện tại. Nếu không có tài khoản thì dừng thao tác yêu cầu đăng nhập. Tài khoản này xác định người nhập hàng trên phiếu nhập hoặc người bán trên đơn hàng. |
| Spring Security | Cấu hình trang đăng nhập, đăng xuất, các đường dẫn theo vai trò và xử lý 403. Không lưu mật khẩu dạng rõ. Tầng nghiệp vụ kiểm tra thêm quyền sở hữu đơn. |
| Order và OrderLine | Tạo đơn bằng mã tài khoản người bán và phương thức mô phỏng. Dùng addOrderLine với sản phẩm và số lượng đã kiểm tra. Order lưu mã người bán, không cần tạo thêm bảng nhân viên chỉ để ghi đơn. |
| OrderManagement | save lưu đơn, payOrder trả về kết quả thanh toán, completeOrder hoàn tất đơn. get lấy đơn theo mã. findBy nhận trạng thái hoặc tài khoản để truy vấn lịch sử. |
| InventoryListeners | Mặc định lắng nghe OrderCompleted và gọi verifyAndUpdate để kiểm tra, cập nhật kho. Kiểm tra cấu hình trước khi tích hợp để chỉ có một nơi trừ kho. |

**Ví dụ về giá bán.** Trong mã nguồn OrderLine của bản 10.0.0, trường price bằng đơn giá nhân số lượng. Bán 3 gói giá 50.000 đồng thì dòng đơn lưu 150.000 đồng. Trang chi tiết hiển thị đơn giá bằng thành tiền dòng chia số lượng dương, tức 50.000 đồng. Cách này áp dụng cho phạm vi hiện tại, bán theo đơn vị nguyên và chưa giảm giá. Không nhân 150.000 với 3 lần nữa.

### 2.2. Vòng đời đơn hàng · Mục 3.4

Giỏ hàng chưa phải là đơn. Nhóm kiểm tra giỏ trước khi tạo đơn. Chỉ đơn hoàn tất mới xuất hiện trong lịch sử bán hàng. Sơ đồ mô tả điều kiện nghiệp vụ để hoàn tất đơn. Trong Salespoint 10.0.0, theo cấu hình mặc định, sự kiện `OrderCompleted` kích hoạt việc kiểm tra và cập nhật tồn kho. Nếu bước này thất bại, giao dịch phải được hoàn tác.

[Ảnh PNG](so-do/01-trang-thai.png) · [Nguồn PlantUML](so-do/01-trang-thai.puml)

```plantuml
@startuml
skinparam dpi 240
skinparam defaultFontName Arial
skinparam defaultFontSize 15
skinparam defaultFontColor #142F4C
skinparam ArrowColor #38516B
skinparam ArrowFontColor #163455
skinparam ArrowFontSize 13
skinparam shadowing false
skinparam roundcorner 8
skinparam nodesep 38
skinparam ranksep 46
skinparam classAttributeIconSize 0
skinparam classBackgroundColor #EFF6FF
skinparam classBorderColor #315B85
skinparam componentBackgroundColor #EFF6FF
skinparam componentBorderColor #315B85
skinparam stateBackgroundColor #EFF6FF
skinparam stateBorderColor #315B85
skinparam packageStyle rectangle
skinparam packageBorderColor #8EA7BC
skinparam packageBackgroundColor #FAFCFF
skinparam packageFontSize 14
skinparam padding 5
hide empty description
state "Đơn mới tạo\nOPEN" as OPEN
state "Đã thanh toán\nPAID" as PAID
state "Đã hoàn tất\nCOMPLETED" as COMPLETED #D5F5EB
[*] --> OPEN
OPEN --> PAID : payOrder()\n[đã chọn phương thức thanh toán]
PAID --> COMPLETED : completeOrder()\n[đủ tồn kho] / cập nhật kho
COMPLETED --> [*]
@enduml
```

| Trạng thái | Ý nghĩa và điều kiện |
|---|---|
| OPEN | Đơn mới tạo. Phải có phương thức thanh toán hợp lệ trước khi gọi payOrder. |
| PAID | Thanh toán mô phỏng thành công. Chỉ từ trạng thái này mới gọi completeOrder. |
| COMPLETED | Đơn hoàn tất. Chỉ trả mã đơn thành công sau khi giao dịch được xác nhận. |
| CANCELED | Salespoint hỗ trợ hủy chủ động qua cancelOrder. Nhóm chưa chọn chức năng hủy đơn nên trạng thái này nằm ngoài luồng chính. |

**Lưu ý về tên trạng thái.** Salespoint dùng CANCELED, còn [UML hiện có](../UML_PLANTUML.md) và bản mô tả SQL dùng CANCELLED. Giao dịch bị hoàn tác không tự tạo một đơn đã hủy. Vì vậy sơ đồ trên tách lỗi giao dịch khỏi hành động hủy chủ động.

### 2.3. Kiến trúc và các thành phần · Mục 4.1–4.2

Ứng dụng chạy trong một tiến trình Spring Boot. Người dùng thao tác trên các trang Thymeleaf. Spring Security kiểm tra quyền trước khi yêu cầu đến controller. Các service xử lý quy tắc nghiệp vụ và sử dụng Salespoint để đọc, ghi dữ liệu.

[Ảnh PNG](so-do/02-thanh-phan.png) · [Nguồn PlantUML](so-do/02-thanh-phan.puml)

```plantuml
@startuml
skinparam dpi 240
skinparam defaultFontName Arial
skinparam defaultFontSize 15
skinparam defaultFontColor #142F4C
skinparam ArrowColor #38516B
skinparam ArrowFontColor #163455
skinparam ArrowFontSize 13
skinparam shadowing false
skinparam roundcorner 8
skinparam nodesep 38
skinparam ranksep 46
skinparam classAttributeIconSize 0
skinparam classBackgroundColor #EFF6FF
skinparam classBorderColor #315B85
skinparam componentBackgroundColor #EFF6FF
skinparam componentBorderColor #315B85
skinparam stateBackgroundColor #EFF6FF
skinparam stateBorderColor #315B85
skinparam packageStyle rectangle
skinparam packageBorderColor #8EA7BC
skinparam packageBackgroundColor #FAFCFF
skinparam packageFontSize 14
skinparam padding 5
skinparam componentStyle uml2
component "Giao diện web\nThymeleaf" as UI
component "Spring Security" as Security
component "Spring MVC\nCác controller" as Web
component "Thanh toán" as Sale
component "Sản phẩm và kho" as Stock
component "Đơn hàng" as Orders
component "Tài khoản hiện tại" as Current
component "Catalog và Inventory" as Inv #D5F5EB
component "Orders" as OM #D5F5EB
component "User Accounts" as UA #D5F5EB
component "Lưu trữ qua JPA" as Store
UI ..> Web
Web ..> Security
Web ..> Sale
Web ..> Orders
Web ..> Stock
Sale ..> Orders
Sale ..> Stock
Sale ..> Current
Sale ..> OM
Orders ..> OM
Orders ..> Current
Stock ..> Inv
Stock ..> Current
Stock ..> Store : phiếu nhập
Security ..> UA
Current ..> UA
Inv ..> OM : nhận OrderCompleted
Inv ..> Store
OM ..> Store
UA ..> Store
@enduml
```

| Đường dẫn dự kiến | Xử lý | Ai được sử dụng? |
|---|---|---|
| GET /login, POST /login | Hiển thị biểu mẫu và xác thực | Người chưa đăng nhập |
| POST /logout | Kết thúc phiên | Người đã đăng nhập |
| GET /products, GET /inventory | Tra sản phẩm, xem tồn | Cả hai vai trò |
| POST /products, POST /products/{id}/edit, POST /products/{id}/deactivate | Thêm, sửa, ngừng bán | Quản lý |
| POST /inventory/restock | Nhập hàng | Quản lý |
| /cart và POST /checkout | Thao tác giỏ và chốt giao dịch | Nhân viên |
| GET /orders, GET /orders/{id} | Xem danh sách và chi tiết | Quản lý xem tất cả, nhân viên chỉ xem đơn của mình |

Hệ thống áp dụng cùng quy tắc cho cả trang biểu mẫu và thao tác ghi. Việc tạo đơn do CheckoutService gọi nội bộ, tránh cho phép trình duyệt tự gửi người bán hoặc trạng thái hoàn tất.

### 2.4. Thiết kế lớp tài khoản và đơn hàng · Mục 4.3

[Ảnh PNG](so-do/03-lop-thiet-ke.png) · [Nguồn PlantUML](so-do/03-lop-thiet-ke.puml)

```plantuml
@startuml
skinparam dpi 240
skinparam defaultFontName Arial
skinparam defaultFontSize 15
skinparam defaultFontColor #142F4C
skinparam ArrowColor #38516B
skinparam ArrowFontColor #163455
skinparam ArrowFontSize 13
skinparam shadowing false
skinparam roundcorner 8
skinparam nodesep 38
skinparam ranksep 46
skinparam classAttributeIconSize 0
skinparam classBackgroundColor #EFF6FF
skinparam classBorderColor #315B85
skinparam componentBackgroundColor #EFF6FF
skinparam componentBorderColor #315B85
skinparam stateBackgroundColor #EFF6FF
skinparam stateBorderColor #315B85
skinparam packageStyle rectangle
skinparam packageBorderColor #8EA7BC
skinparam packageBackgroundColor #FAFCFF
skinparam packageFontSize 14
skinparam padding 5
hide empty members
hide circle
skinparam classFontStyle bold
class CheckoutService {
  +checkout(cart: Cart, payment: PaymentMethod): Order
}
class OrderController {
  +listOrders(): String
  +showOrder(id: OrderIdentifier): String
}
class OrderService {
  +createOrder(seller: UserAccount, lines: List<ValidatedLine>, payment: PaymentMethod): Order
  +listVisibleOrders(): List<Order>
  +getVisibleOrder(id: OrderIdentifier): Order
}
class CurrentUserService {
  +requireCurrentUser(): UserAccount
}
class InventoryService {
  +validate(cart: Cart): List<ValidatedLine>
}
interface AuthenticationManagement <<interface>> #D5F5EB {
  +getCurrentUser(): Optional<UserAccount>
}
interface "OrderManagement" as OM <<interface>> #D5F5EB {
  +save(order: Order): Order
  +payOrder(order: Order): boolean
  +completeOrder(order: Order): void
  +get(id: OrderIdentifier): Optional<Order>
}
class UserAccount #D5F5EB {
  +getId(): UserAccountIdentifier
}
class Order #D5F5EB {
  -userAccountIdentifier: UserAccountIdentifier
  -orderStatus: OrderStatus
  +addOrderLine(product: Product, quantity: Quantity): OrderLine
  +getTotal(): MonetaryAmount
}
class OrderLine #D5F5EB {
  -productIdentifier: ProductIdentifier
  -productName: String
  -price: MonetaryAmount
  -quantity: Quantity
}
OrderController ..> OrderService
CheckoutService ..> InventoryService
CheckoutService ..> OrderService
CheckoutService ..> CurrentUserService
CheckoutService ..> OM
OrderService ..> CurrentUserService
OrderService ..> OM
CurrentUserService ..> AuthenticationManagement
AuthenticationManagement ..> UserAccount
OM ..> Order
Order "1" *-down- "0..*" OrderLine
@enduml
```

- **CurrentUserService** cung cấp tài khoản đang đăng nhập cho cả ba thành viên. Người bán được xác định từ phiên trên máy chủ.
- **OrderController** nhận yêu cầu xem đơn và chọn trang hiển thị. **OrderService** chịu trách nhiệm kiểm tra quyền và truy vấn. Cả trang danh sách lẫn chi tiết đều phải qua service.
- **OrderService.createOrder** nhận các dòng hàng đã được CheckoutService kiểm tra, tạo đơn, thêm dòng và trả về đối tượng do OrderManagement.save trả về. CheckoutService dùng chính đối tượng đó để thanh toán và hoàn tất. Đơn mới tạo có thể tạm thời chưa có dòng, nhưng đơn hoàn tất phải có ít nhất một dòng.

**Dữ liệu trao đổi.** ValidatedLine là dòng hàng đã kiểm tra, gồm sản phẩm và số lượng. OrderManagement trong hình được dùng với kiểu Order. Các lớp nền màu xanh lục thuộc Salespoint.

### 2.5. Quy trình ghi nhận giao dịch bán hàng · Mục 4.4

| Bước | Thành phần xử lý | Nội dung |
|---|---|---|
| 1 | CheckoutService | Mở giao dịch, lấy tài khoản từ phiên và kiểm tra quyền bán hàng. |
| 2 | CheckoutService và dịch vụ sản phẩm, kho | Kiểm tra giỏ không rỗng, số lượng nguyên dương, hàng còn bán, còn hạn, giá hợp lệ và đủ tồn. Tính lại tổng từ giá trên máy chủ. |
| 3 | OrderService | Tạo Order có người bán và phương thức thanh toán. Thêm từng dòng với sản phẩm và số lượng đã kiểm tra rồi lưu trong giao dịch đang mở. |
| 4 | CheckoutService | Gọi payOrder. Nếu trả về false, dừng và phát sinh lỗi để hoàn tác. Không bỏ qua giá trị trả về. |
| 5 | CheckoutService và Salespoint | Gọi completeOrder. Theo cấu hình mặc định, Salespoint xử lý sự kiện hoàn tất và cập nhật tồn. Không trừ thủ công thêm lần nữa. |
| 6 | Thanh toán và tra cứu đơn | Sau khi giao dịch thành công, xóa giỏ và chuyển đến /orders/{id}. OrderService kiểm tra quyền rồi hiển thị đơn. |

Nếu lưu đơn thất bại hoặc Salespoint phát sinh OrderCompletionFailure, để lỗi thoát khỏi phương thức giao dịch để hoàn tác. Hiển thị lỗi sau khi hoàn tác và giữ giỏ để sửa. Không cho phần lưu đơn tự mở một giao dịch độc lập.

**Cách tra cứu.** Quản lý dùng findBy(OrderStatus.COMPLETED). Nhân viên dùng findBy(tài khoản hiện tại) rồi chỉ lấy đơn COMPLETED. Khi mở chi tiết, gọi get theo mã, kiểm tra đơn tồn tại, so sánh mã tài khoản người bán với mã người đang đăng nhập nếu là nhân viên, sau đó kiểm tra trạng thái. Chỉ trả dữ liệu được phép xem.

### 2.6. Mô hình dữ liệu toàn hệ thống · Mục 4.6

Đây là sơ đồ quan hệ ở mức thiết kế, dựa trên [schema.sql](../../petshopsalepoint/src/main/resources/db/schema.sql). Tên cột và khóa vật lý cần đối chiếu lại với cơ sở dữ liệu Hibernate tạo ra khi chạy ứng dụng. PK biểu thị khóa định danh ở mức logic. Liên kết giữa đơn và dòng đơn có thể được lưu qua bảng nối.

[Ảnh PNG](so-do/04-du-lieu.png) · [Nguồn PlantUML](so-do/04-du-lieu.puml)

```plantuml
@startuml
skinparam dpi 240
skinparam defaultFontName Arial
skinparam defaultFontSize 15
skinparam defaultFontColor #142F4C
skinparam ArrowColor #38516B
skinparam ArrowFontColor #163455
skinparam ArrowFontSize 13
skinparam shadowing false
skinparam roundcorner 8
skinparam nodesep 38
skinparam ranksep 46
skinparam classAttributeIconSize 0
skinparam classBackgroundColor #EFF6FF
skinparam classBorderColor #315B85
skinparam componentBackgroundColor #EFF6FF
skinparam componentBorderColor #315B85
skinparam stateBackgroundColor #EFF6FF
skinparam stateBorderColor #315B85
skinparam packageStyle rectangle
skinparam packageBorderColor #8EA7BC
skinparam packageBackgroundColor #FAFCFF
skinparam packageFontSize 14
skinparam padding 5
hide circle
entity "Tài khoản" as U #D5F5EB {
  * userAccountId : PK
  --
  username : unique
  password
  enabled
}
entity "Vai trò tài khoản" as R #D5F5EB {
  * userAccountId : PK
  * roleName : PK
}
entity "Đơn hàng" as O #D5F5EB {
  * orderId : PK
  --
  userAccountIdentifier
  dateCreated
  orderStatus
  paymentMethod
}
entity "Dòng đơn hàng" as L #D5F5EB {
  * orderLineId : PK
  --
  productIdentifier
  productName
  quantity
  price
}
entity "Sản phẩm" as P {
  * productId : PK
  --
  sku : unique
  name
  price
  productCategory
  petType
  weightGrams
  expiryDate
  active
}
entity "Nhãn sản phẩm" as C #D5F5EB {
  * productId : PK
  * category : PK
}
entity "Tồn kho" as I #D5F5EB {
  * inventoryItemId : PK
  --
  productId : unique
  quantity
}
entity "Phiếu nhập" as S {
  * id : PK
  --
  productId
  productSku
  productName
  quantityAdded
  performedBy
  createdAt
  note
}
U ||--o{ R : có
U ||..o{ O : người bán
O ||--o{ L : gồm
P ||..o{ L : hàng đã bán
P ||--o| I : số tồn
P ||--o{ C : có
P ||--o{ S : nhập
U ||..o{ S : người nhập
@enduml
```

- **Salespoint quản lý** tài khoản, quyền, sản phẩm, tồn hiện tại, đơn và dòng đơn. Một tài khoản có thể bán nhiều đơn. Với mô hình UniqueInventory, mỗi sản phẩm có tối đa một bản ghi tồn.
- **Nhóm bổ sung** thông tin đặc thù của sản phẩm và phiếu nhập. Một sản phẩm có thể có nhiều phiếu. Phiếu lưu tên người nhập ở thời điểm nhập. Các đường nét đứt biểu thị liên hệ nghiệp vụ qua tên hoặc mã, không khẳng định có ràng buộc khóa ngoại vật lý.
- **Giữ lịch sử** bằng tên, mã, số lượng và thành tiền trên dòng đơn. Không xóa cứng sản phẩm đã bán. Tổng đơn được lấy từ dữ liệu đơn, không tính lại theo giá mới trong danh mục.

## 3. Những điểm cần thống nhất trước khi lập trình

| Nghiệp vụ | Cách xử lý đã đề xuất | Nội dung cần thống nhất |
|---|---|---|
| Sản phẩm và nhập kho | Bảng quyền, cách lấy người nhập hàng, quan hệ dữ liệu sản phẩm và phiếu nhập | Tên trường chính thức, cách nhận diện SKU và mã nội bộ, điều kiện còn bán và còn hạn |
| Bán hàng và thanh toán | Cách lấy người bán, tạo đơn, báo lỗi và mở chi tiết đơn | Dữ liệu từng dòng đã kiểm tra, phương thức thanh toán và xác nhận CheckoutService quản lý giao dịch chung |
| Cả nhóm | Hai đặc tả, sơ đồ trạng thái, thành phần, lớp và dữ liệu | Thống nhất tên lớp, đường dẫn, cách xử lý thiếu kho và quyền xem lịch sử trước khi ghép vào báo cáo |

### Ví dụ để cùng kiểm tra thiết kế

Dùng hai nhân viên A, B và một quản lý. Sau khi nhập kho, CAT-01 có 12 gói, giá 50.000 đồng/gói.

| Tình huống | Kết quả cần đạt khi triển khai |
|---|---|
| A bán 3 gói | Một đơn hoàn tất của A, tổng 150.000 đồng. Kho còn 9. |
| A và quản lý mở đơn | Cả hai xem được tên hàng, số lượng 3, đơn giá 50.000 đồng và tổng 150.000 đồng. |
| B mở danh sách rồi nhập trực tiếp mã đơn của A | Danh sách không có đơn của A. Trang chi tiết trả 403. |
| A thử bán 10 gói | Báo thiếu hàng. Không có đơn thành công mới. Kho còn 9. |
| Lỗi khi lưu đơn dù đủ hàng | Không ghi nhận giao dịch thành công, không giảm tồn, giỏ còn để điều chỉnh. |
| Quản lý đổi giá rồi ngừng bán, sau đó khởi động lại | Đơn cũ vẫn giữ giá 50.000 đồng/gói. Sản phẩm không được bán mới. |

### Tài liệu đối chiếu

- [Phân công ba thành viên](../PHAN_CONG_3_THANH_VIEN_OOSD_new.md), [đặc tả yêu cầu](../SRS.md) và [các sơ đồ chung](../UML_PLANTUML.md).
- Mô tả đồ án OOSD, mục 5–9, mẫu báo cáo chương 2–5 và phiếu đánh giá A1.2–A1.5, B.2–B.4.
- Mã nguồn Salespoint 10.0.0 trong salespoint-framework-10.0.0-sources.jar, đặc biệt là Role, AuthenticationManagement, UserAccountManagement, Order, OrderLine, OrderStatus, OrderManagement, PersistentOrderManagement và InventoryListeners.

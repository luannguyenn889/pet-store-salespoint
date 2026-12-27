# Phân tích yêu cầu và thiết kế bán hàng tại quầy

**Đề tài 11 · Hệ thống quản lý cửa hàng đồ dùng thú cưng**

**Phần TV2 · FR-07, FR-08, FR-09, FR-11**

Nhân viên dùng màn hình bán hàng để tìm sản phẩm, lập giỏ, kiểm tra số tiền và xác nhận thanh toán mô phỏng. Một lần bán thành công tạo một đơn hàng và giảm kho theo số lượng bán. Nhân viên có thể sửa giỏ và thử lại nếu thiếu hàng hoặc giao dịch gặp lỗi.

| Giai đoạn | Nội dung | Vị trí ghép báo cáo |
|---|---|---|
| Giai đoạn 1 · Phân tích yêu cầu | Phạm vi, tác nhân, quy tắc nghiệp vụ, đặc tả UC-04 và tiêu chí nghiệm thu | Mục 2.6 |
| Giai đoạn 2 · Phân tích và thiết kế | Lớp phân tích, sơ đồ tuần tự, lớp thiết kế, phối hợp lớp và mẫu thiết kế | Mục 3.2–3.3, 4.3–4.5 |
| Tích hợp và kiểm chứng | Tái sử dụng Salespoint và truy vết yêu cầu sang kiểm thử | Chương 5, mục 6.4 |

[Đặc tả yêu cầu chung của nhóm](https://github.com/luannguyenn889/pet-store-salespoint/blob/feature/dev/docs/SRS.md) · [Bản mã dùng để đối chiếu](https://github.com/luannguyenn889/pet-store-salespoint/tree/25cad0208a814ce02a00071239ceedeff03852f2)

## 1. Giai đoạn 1 · Phân tích yêu cầu

### 1.1. Phạm vi và yêu cầu chức năng

| Mã | Yêu cầu | Điều kiện đạt |
|---|---|---|
| FR-07 | Tạo và cập nhật giỏ hàng | Nhân viên tạo giỏ hoặc thêm món đầu tiên để mở giỏ trong phiên. Có thể thêm, tăng, giảm, nhập số lượng, xóa từng dòng và làm trống. Khi thêm, hệ thống kiểm tra hàng đang bán, chưa hết hạn và có tồn. |
| FR-08 | Tính tiền | Máy chủ tính thành tiền từng dòng và tổng giỏ theo đơn giá sản phẩm. Mỗi lần thay đổi giỏ, giao diện hiển thị lại kết quả tính từ máy chủ. Khi xác nhận, máy chủ đọc lại giá trong danh mục để tính tiền bán. |
| FR-09 | Xác nhận bán hàng | Nhân viên chọn Tiền mặt, Chuyển khoản hoặc Thẻ. Hệ thống kiểm tra giỏ, giá, số lượng, trạng thái bán, hạn dùng và tồn kho. Thành công thì hiển thị mã đơn, phương thức và tổng tiền. |
| FR-11 | Cập nhật tồn kho | Tồn kho giảm đúng số lượng đã bán khi đơn hoàn tất. Khi giao dịch thất bại, hệ thống giữ nguyên số đơn và tồn kho. |

Luồng bán sử dụng danh mục và tồn kho của TV1 theo FR-03 và FR-05. Nó dùng danh tính và quyền truy cập của TV3 theo FR-01 và FR-02. FR-10 lưu giao dịch, còn FR-12 cho người có quyền mở đơn từ thẻ kết quả. Ba phương thức thanh toán đều mô phỏng tại quầy. Giá và số tiền hiển thị bằng đồng Việt Nam.

### 1.2. Tác nhân và quyền thao tác

| Thao tác | Quản lý | Nhân viên bán hàng |
|---|---|---|
| Tìm sản phẩm và xem tồn ở danh mục hoặc trang kho | Có | Có |
| Tạo, sửa giỏ và mở màn hình bán hàng | Không | Có |
| Xác nhận thanh toán mô phỏng | Không | Có |
| Nhập hàng | Có | Không |
| Xem đơn đã hoàn tất | Tất cả đơn của cửa hàng | Các đơn do mình bán |

Nhân viên là tác nhân chính của UC-04. Quản lý chuẩn bị hàng và tồn kho qua UC-03. Hệ thống tự ghi đơn và cập nhật tồn khi thực hiện UC-04.

### 1.3. Quy tắc nghiệp vụ và yêu cầu phi chức năng liên quan

| Mã trong SRS | Áp dụng cho bán hàng |
|---|---|
| BR-01 | Chỉ nhận số lượng nguyên dương. Khi dòng còn một đơn vị, nhân viên dùng nút xóa để bỏ dòng. |
| BR-02, BR-03 | Chặn thêm và chặn xác nhận đối với hàng ngừng bán hoặc thực phẩm hết hạn. Ngày hết hạn bằng ngày hiện tại vẫn hợp lệ theo cách xác định hạn dùng của danh mục. |
| BR-04 | Thành tiền dòng bằng đơn giá nhân số lượng. Tổng bằng tổng thành tiền các dòng. Giá dùng để chốt đơn lấy lại từ danh mục phía máy chủ. |
| BR-05, BR-06 | Tại bước xác nhận, kiểm tra tồn của từng sản phẩm. Nếu một dòng thiếu, từ chối toàn bộ lượt bán và báo tên hàng, SKU nếu có, số còn và số yêu cầu. |
| BR-07 | Ghi đơn và giảm kho cùng thành công hoặc cùng được hoàn tác. Mỗi đơn hoàn tất chỉ làm giảm kho một lần. |
| BR-08 | Hóa đơn giữ tên và giá tại lúc bán. Người xem vẫn thấy giá đã bán khi giá trong danh mục thay đổi. |
| BR-09, BR-10 | Chỉ nhân viên được bán hàng. Quyền xem hóa đơn được kiểm tra lần nữa khi mở chi tiết. |
| NFR-01 | Màn hình tiếng Việt, thông báo đủ cụ thể để nhân viên sửa lỗi. SRS đặt mục tiêu hoàn thành một lượt bán đơn giản trong tối đa 5 thao tác. |
| NFR-03, NFR-04 | Máy chủ kiểm tra quyền. Đơn hoàn tất và tồn kho phải đọc lại được sau khi mở lại ứng dụng. |
| NFR-05, NFR-07 | Tách giao diện, điều phối nghiệp vụ và truy cập dữ liệu. Kiểm thử các trường hợp tính tiền, thiếu tồn, bán thành công, hoàn tác và phân quyền. |

### 1.4. UC-04 · Bán hàng tại quầy

| Thuộc tính | Nội dung |
|---|---|
| Tác nhân chính | Nhân viên bán hàng có quyền `ROLE_STAFF` |
| Mục tiêu | Hoàn tất một lượt bán, ghi đúng đơn và giảm tồn theo số đã bán |
| Tiền điều kiện | Nhân viên đã đăng nhập. Để bán thành công, giỏ cần có ít nhất một sản phẩm được phép bán và đủ tồn. |
| Sự kiện kích hoạt | Nhân viên mở **Bán hàng & Giỏ** để phục vụ khách. |
| Dữ liệu vào | Từ khóa tên hoặc SKU, loại thú cưng, sản phẩm, số lượng và phương thức thanh toán mô phỏng |
| Hậu điều kiện thành công | Có một đơn hoàn tất gắn với nhân viên, thời gian, phương thức và các dòng hàng tại giá lúc bán. Tồn giảm đúng số lượng. Giỏ được dọn sau khi giao dịch thành công. Màn hình hiển thị mã đơn và liên kết hóa đơn. |
| Hậu điều kiện thất bại | Nhân viên thấy nguyên nhân và giữ giỏ để sửa hoặc thử lại. Lượt bán không tạo đơn hoàn tất và không làm giảm tồn kho. |

**Luồng chính**

1. Nhân viên tìm theo tên hoặc SKU. Có thể lọc theo loại thú cưng trên màn hình bán hàng.
2. Hệ thống hiển thị giá, tồn và trạng thái từng sản phẩm. Sản phẩm có thể bán xuất hiện trước các sản phẩm hết hàng, hết hạn hoặc ngừng bán.
3. Nhân viên chọn **Tạo giỏ hàng mới** hoặc thêm trực tiếp món đầu tiên. Hệ thống kiểm tra sản phẩm và số lượng rồi thêm vào giỏ của phiên hiện tại.
4. Nhân viên thêm món, thay đổi số lượng, xóa một dòng hoặc làm trống giỏ. Máy chủ tính lại thành tiền từng dòng và tổng cộng sau mỗi thay đổi.
5. Với giỏ có hàng, nhân viên chọn **Tiền mặt**, **Chuyển khoản** hoặc **Thẻ**, rồi chọn **Xác nhận thanh toán**.
6. Máy chủ đọc lại giá, trạng thái bán, hạn dùng và tồn. Khi toàn bộ các dòng hợp lệ, hệ thống tính tổng tiền bán từ dữ liệu vừa kiểm tra.
7. Hệ thống ghi đơn với tài khoản nhân viên hiện tại, các dòng hàng và phương thức đã chọn. Đơn được hoàn tất và kho giảm trong cùng giao dịch.
8. Sau khi giao dịch thành công, hệ thống dọn giỏ và hiển thị thẻ xác nhận. Nhân viên có thể mở hóa đơn theo quyền xem đơn của mình.

| Bước và tình huống | Cách xử lý |
|---|---|
| 1a · Không tìm thấy sản phẩm | Hiển thị kết quả trống. Giỏ đang lập vẫn có thể tiếp tục sử dụng. |
| 3a, 4a · Số lượng bỏ trống, bằng 0, âm, lẻ hoặc sai định dạng | Từ chối thao tác nhập số và giữ dữ liệu giỏ trước đó. |
| 3b · Hàng hết tồn, ngừng bán hoặc hết hạn | Khóa thao tác thêm trên giao diện. Máy chủ cũng chặn khi nhận yêu cầu thêm. |
| 4b · Nhân viên giảm một dòng đang có số lượng 1 | Giữ số lượng 1 và hướng dẫn dùng nút xóa. |
| 5a · Giỏ rỗng hoặc phương thức thiếu hay không hợp lệ | Không xác nhận giao dịch. Máy chủ trả thông báo tương ứng nếu nhận yêu cầu. |
| 6a · Hàng đổi trạng thái, hết hạn hoặc không còn tồn đủ sau khi đã thêm | Từ chối giao dịch, chưa ghi đơn và giữ giỏ. Trường hợp thiếu tồn nêu rõ số còn và số yêu cầu. |
| 6b · Giá danh mục thay đổi hoặc yêu cầu phía trình duyệt có tổng tiền khác | Tính và ghi tiền theo giá hiện tại trong danh mục. Kết quả thanh toán hiển thị số tiền máy chủ đã tính. |
| 7a · Ghi đơn, ghi nhận thanh toán hoặc hoàn tất đơn gặp lỗi | Hoàn tác giao dịch, giữ giỏ và hiển thị thông báo để nhân viên thử lại. |
| 7b · Hai nhân viên cùng xác nhận mua đơn vị cuối | Chỉ lượt có đủ tồn lúc được xử lý hoàn tất. Lượt còn lại nhận thông báo thiếu hàng. |

**Phạm vi lọc.** Màn hình bán hàng hỗ trợ `keyword` theo tên hoặc SKU và `petType` theo loại thú cưng. Lọc nhóm hàng trong SRS được hỗ trợ tại màn hình danh mục của TV1.

### 1.5. Tiêu chí nghiệm thu

| Ca | Dữ liệu hoặc thao tác | Kết quả mong đợi |
|---|---|---|
| T-01 · Tính tổng | 2 gói × 50.000 ₫ và 3 món × 20.000 ₫. Sau đó xóa dòng thứ hai. | Tổng lần lượt 160.000 ₫ và 100.000 ₫. |
| T-02, T-03, T-04 · Dữ liệu không hợp lệ | Nhập 0, số âm hoặc số lẻ. Thử thêm hàng ngừng bán hoặc thực phẩm hết hạn. | Máy chủ từ chối, giữ trạng thái giỏ trước thao tác. |
| T-05 · Vượt tồn | Còn 9 gói CAT-01, yêu cầu 10. | Báo còn 9, yêu cầu 10. Giỏ giữ yêu cầu 10, tồn và số đơn không đổi. |
| T-06 · Bán thành công | CAT-01 tồn 12. Đổi từ 4 gói xuống 3 rồi xác nhận. | Tổng giỏ từ 200.000 ₫ xuống 150.000 ₫. Lưu một đơn hoàn tất, tồn còn 9. |
| T-07 · Lỗi khi hoàn tất | Phát sinh lỗi sau khi bước hoàn tất đã ghi nhận thay đổi trong giao dịch. | Đơn và thay đổi tồn được hoàn tác. Giỏ vẫn giữ để thử lại. |
| T-08 · Giá trên hóa đơn | Bán 3 gói giá 50.000 ₫ rồi đổi giá trong danh mục. | Hóa đơn cũ giữ đơn giá 50.000 ₫ và tổng 150.000 ₫. |
| T-09, T-10 · Phân quyền | Quản lý gửi yêu cầu bán. Nhân viên khác mở mã đơn của người bán. | Cả hai yêu cầu trái quyền nhận HTTP 403. |

## 2. Giai đoạn 2 · Phân tích và thiết kế hệ thống

### 2.1. Các lớp phân tích · Mục 3.2

| Khái niệm | Trách nhiệm và quan hệ |
|---|---|
| Nhân viên bán hàng | Lập giỏ trong phiên. Một nhân viên có thể bán nhiều đơn, mỗi đơn có một người bán. |
| Giỏ hàng và dòng giỏ | Giỏ có thể rỗng hoặc có nhiều dòng. Mỗi dòng giữ một sản phẩm và số lượng đang yêu cầu. |
| Sản phẩm và tồn kho | Sản phẩm cung cấp mã SKU, tên, giá, trạng thái bán và hạn dùng nếu có. Một sản phẩm có tối đa một bản ghi tồn theo mô hình kho duy nhất. |
| Đơn hàng và dòng đơn | Đơn hoàn tất có ít nhất một dòng. Dòng đơn lưu thông tin lúc bán để hóa đơn vẫn đúng khi danh mục đổi tên hoặc giá. |
| Phương thức thanh toán | Đơn ghi nhận đúng một trong ba phương thức mô phỏng. |

[Ảnh sơ đồ lớp phân tích](so-do/UC-04-lop-phan-tich.png) · [Nguồn PlantUML](so-do/UC-04-lop-phan-tich.puml)

![Lớp phân tích UC-04](so-do/UC-04-lop-phan-tich.png)

### 2.2. Sơ đồ tuần tự bán hàng · Mục 3.3

Sơ đồ đi từ mở giỏ đến nhận mã đơn. Nhánh kiểm tra dữ liệu thể hiện trường hợp thiếu tồn hoặc hàng không đủ điều kiện bán. Nhánh lưu giao dịch thể hiện lỗi khi lưu, ghi nhận thanh toán hoặc hoàn tất, kể cả khi tồn đã được thay đổi bên trong transaction.

[Ảnh sơ đồ tuần tự](so-do/UC-04-ban-hang.png) · [Nguồn PlantUML](so-do/UC-04-ban-hang.puml)

![Tuần tự UC-04 Bán hàng tại quầy](so-do/UC-04-ban-hang.png)

### 2.3. Thiết kế lớp · Mục 4.3

Sơ đồ phân biệt các lớp của TV2, dịch vụ do TV1 và TV3 cung cấp, cùng các lớp Salespoint. Các phương thức hiển thị là những điểm gọi chính trong luồng bán hàng.

[Ảnh sơ đồ lớp thiết kế](so-do/UC-04-lop-thiet-ke.png) · [Nguồn PlantUML](so-do/UC-04-lop-thiet-ke.puml)

![Lớp thiết kế UC-04](so-do/UC-04-lop-thiet-ke.png)

### 2.4. Luồng phối hợp giữa các lớp · Mục 4.4

| Thành phần | Trách nhiệm trong luồng bán |
|---|---|
| `cart.html` và `menu.html` | Dùng bố cục chung. Cột trái tìm/lọc sản phẩm. Cột phải hiển thị dòng giỏ, tổng tiền và lựa chọn thanh toán. Nút xóa nằm cạnh cụm số lượng. |
| `CartController` và `CartSessionFilter` | Mở `GET /cart` và xử lý `POST /cart/{create,add,increase,decrease,update,remove,clear}`. Dùng `@SessionAttributes("cart")` để giữ giỏ theo phiên. Bộ lọc tuần tự hóa yêu cầu giỏ và checkout trong cùng phiên. |
| `CartService` và `CartItemView` | Đọc sản phẩm, kiểm tra số lượng và điều kiện khi thêm. Dùng `CartItem.getPrice()` cho thành tiền và `Cart.getPrice()` cho tổng giỏ. Chuyển dữ liệu từng dòng sang dạng hiển thị. |
| `CheckoutController` | Nhận `POST /checkout`, đọc giỏ từ phiên và kiểm tra mã phương thức. Trả về `/cart` kèm thông báo lỗi hoặc thẻ hóa đơn. |
| `CheckoutService` | Đọc lại sản phẩm theo ID, dựng giỏ kiểm tra từ giá mới nhất, kiểm tra tồn và gọi `OrderService.createAndCompleteOrder`. Trả `Receipt` gồm mã đơn, tổng tiền theo VND và nhãn phương thức. |
| `InventoryService`, `PetProductCatalog` của TV1 | Đọc tồn và kiểm tra tất cả dòng. Checkout lấy khóa qua `lockProductForStockUpdate` và `findForStockUpdate`. Nhập kho lấy cùng khóa sản phẩm. |
| `OrderService`, `CurrentUserService` và `OrderController` của TV3 | Lấy tài khoản người bán từ phiên, ghi đơn và dòng hàng, gọi Salespoint để thanh toán và hoàn tất. Trang `/orders/{id}` kiểm tra quyền trước khi trả chi tiết. |

**Giỏ theo phiên.** Controller khởi tạo đối tượng `Cart` khi cần. Cờ `cartCreated` phân biệt giỏ chưa mở với giỏ đã mở nhưng đang trống. Tạo giỏ mới xóa các dòng cũ và bật cờ. Thêm món lần đầu cũng bật cờ. Làm trống xóa dòng, còn xác nhận thành công xóa dòng và bỏ cờ của lượt bán.

**Tính tiền ở hai thời điểm.** Ở màn hình giỏ, máy chủ tính từ các sản phẩm đã đọc vào `Cart`. Khi chốt, `CheckoutService` đọc lại từng sản phẩm và dựng một giỏ kiểm tra mới. Nếu giá đổi sau khi thêm, số tiền lúc chốt theo giá hiện tại. Ví dụ, 3 gói từ 50.000 ₫ đổi lên 55.000 ₫ thì hóa đơn ghi 165.000 ₫. `OrderLine` giữ tên sản phẩm và thành tiền tại thời điểm bán. Với dòng 3 gói ghi 150.000 ₫, chi tiết hóa đơn hiển thị đơn giá 50.000 ₫.

**Phân quyền.** `SecurityConfig` yêu cầu vai trò nhân viên cho `/cart`, `/cart/**` và `/checkout`. Hai controller và `CheckoutService` có kiểm tra `@PreAuthorize`. `OrderService` dùng tài khoản đang đăng nhập để xác định người bán, rồi kiểm tra vai trò và chủ đơn khi tra cứu.

**Giao dịch và xử lý đồng thời.** `CheckoutService.checkout` dùng `@Transactional(isolation = READ_COMMITTED)`. Các sản phẩm trong giỏ được khóa ghi theo thứ tự ID. Sau khi lấy khóa, dịch vụ đọc tồn mới nhất và kiểm tra toàn bộ giỏ trước khi gọi lưu đơn. Khi hai nhân viên cùng yêu cầu gói cuối, giao dịch giữ khóa trước bán thành công. Giao dịch còn lại đọc tồn bằng 0 và báo thiếu hàng. Cùng cơ chế khóa được sử dụng khi quản lý nhập kho cho sản phẩm đó.

**Hoàn tất hay hoàn tác.** Trong cùng transaction, `OrderService` tạo đơn với mã tài khoản và phương thức, thêm dòng hàng rồi gọi `save`, `payOrder` và `completeOrder` theo thứ tự. Salespoint phát `OrderCompleted` khi hoàn tất và listener của kho cập nhật tồn theo dòng đơn. Checkout để listener thực hiện bước giảm kho. Nếu lưu, thanh toán hoặc hoàn tất lỗi, ngoại lệ đi ra khỏi transaction để hoàn tác cả đơn và tồn. Controller dọn giỏ sau khi lời gọi qua proxy transaction trả kết quả thành công.

### 2.5. Mẫu thiết kế · Mục 4.5

| Mẫu | Vấn đề cần giải quyết | Cách áp dụng trong mã |
|---|---|---|
| Facade | Một lần xác nhận cần phối hợp kiểm tra giỏ, khóa sản phẩm, tính lại tiền, đọc kho và lưu đơn. | `CheckoutService.checkout` là điểm điều phối cho `CheckoutController`. Nó gọi `InventoryService` và `OrderService`, giữ phạm vi transaction và trả `Receipt`. |
| Strategy | Đơn hàng cần ghi đúng phương thức đã chọn bằng kiểu thanh toán mà Salespoint hỗ trợ. | `PaymentStrategy.toPaymentMethod()` là hợp đồng chuyển đổi. Enum `PaymentType` thực thi hợp đồng. Tiền mặt trả về `Cash.CASH`; chuyển khoản và thẻ tạo `SimulatedPaymentMethod` mang mã riêng. Phần tra cứu chuyển mã đó về nhãn tiếng Việt. |

### 2.6. Tích hợp Salespoint · Chương 5

Dự án dùng Java 21, Spring Boot 3.3.4 và Salespoint 10.0.0. Bản tích hợp sử dụng Spring MVC và Thymeleaf cho giao diện, Spring Data JPA cho truy cập dữ liệu.

| Thành phần Salespoint | Cách nhóm sử dụng | Phần nhóm bổ sung |
|---|---|---|
| `Catalog`, `Product` | Đọc sản phẩm theo ID, lấy giá trong danh mục. | TV1 mở rộng `PetProduct` với SKU, trạng thái, nhóm và hạn dùng. TV2 dùng giá và thuộc tính này cho giỏ và xác nhận. |
| `Cart`, `CartItem`, `Quantity`, `MonetaryAmount` | Mô hình giỏ, số lượng, thành tiền và tổng. | TV2 giữ giỏ theo phiên, kiểm tra dữ liệu, chuyển sang dạng hiển thị VND. |
| `UniqueInventory`, `UniqueInventoryItem` | Đọc tồn và cập nhật theo sự kiện hoàn tất đơn. | TV1 cung cấp dịch vụ tồn/nhập. TV2 bổ sung khóa ghi sản phẩm và điều phối kiểm tra trước khi bán. |
| `UserAccount`, `Role` | Xác định người bán và quyền thao tác. | TV3 cung cấp tài khoản hiện tại và phân quyền. Phần TV2 dùng quyền nhân viên cho luồng bán. |
| `Order`, `OrderLine`, `OrderManagement` | Tạo dòng đơn với dữ liệu lúc bán, lưu, thanh toán, hoàn tất. | TV3 cung cấp `OrderService` và lịch sử. TV2 gửi giỏ đã kiểm tra và trả mã đơn về giao diện. |
| `PaymentMethod`, `Cash` | Kiểu phương thức gắn với đơn hàng. | Nhóm chuyển `PaymentType` thành phương thức Salespoint và hiển thị đúng nhãn trên hóa đơn. |

**Đồng nhất VND khi lưu đơn.** Với Salespoint 10.0.0, tổng của danh sách phụ phí rỗng có thể mang 0 EUR. Khi `payOrder` phát `OrderPaid`, phần kế toán đọc tổng đơn và phép cộng với giá VND lỗi lệch tiền tệ. `OrderService.savePayAndComplete` thêm một dòng 0 VND nếu chưa có phụ phí. Tổng tiền trên hóa đơn vẫn bằng tổng các dòng hàng.

## 3. Đối chiếu kiểm thử · Mục 6.4

| Phạm vi | Kiểm tra đối chiếu | Minh chứng |
|---|---|---|
| FR-07, FR-08 | Tạo giỏ, tính hai dòng, xóa món, từ chối số lượng sai và thay đổi tổng khi sửa số lượng. | MC-01 đến MC-12, MC-27 và `CartControllerTest`. |
| FR-09 | Chọn phương thức, bán 3 gói, mở hóa đơn và từ chối bán vượt tồn. | MC-14 đến MC-20, MC-26 và `CheckoutControllerTest`. |
| FR-11 | Tồn 12 xuống 9, giao dịch lỗi không làm giảm tiếp. Kiểm thử rollback và hai nhân viên mua đơn vị cuối. | MC-18, MC-19, MC-24, MC-25, MC-26 và `CheckoutControllerTest`. |
| Kết nối FR-10, FR-12 | Cùng mã đơn, kiểm tra quyền xem và đọc lại sau khi khởi động ứng dụng. | MC-17, MC-21 đến MC-23 và MC-29. |

Lượt demo trên `petshop_salespoint` của XAMPP dùng mã đơn `8B6E78D2`, bán 3 gói CAT-01 với tổng 150.000 ₫. Lượt Maven ngày 23/12/2026 ghi nhận 55/55 lượt trên H2 và MySQL 8.0.45. Lượt tích hợp ngày 27/12/2026 đạt 61/61 lượt (44 H2 và 17 MySQL), trong đó TV2 đạt 20/20. Hai ảnh IntelliJ ghi nhận 9 ca giỏ hàng và 11 ca checkout. Ảnh Checkout cập nhật ngày 27/12/2026. Lượt Maven ngày 25/12/2026 trên H2 đạt 42/42 ca, trong đó TV2 đạt 20/20. Ca mới kiểm tra giữ phương thức khi sửa giỏ hoặc thử lại sau lỗi, đồng thời đặt lại Tiền mặt khi tạo giỏ mới hoặc bán thành công. [Mục lục minh chứng TV2](https://github.com/luannguyenn889/pet-store-salespoint/blob/feature/dev/docs/tv2work/minh-chung/README.md)

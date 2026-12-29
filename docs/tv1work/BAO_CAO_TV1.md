# Báo cáo Phần TV1 — Quản lý Sản phẩm, Tồn kho và Nhập hàng

**Đề tài 11 · Hệ thống Quản lý Bán hàng Cửa hàng Đồ dùng Thú cưng (`petshopsalepoint`)**  
**Thành viên thực hiện:** TV1 — Trần Minh Vương (`4651050329`)  
**Phạm vi phụ trách:** `FR-03`, `FR-04` (gồm mở bán lại), `FR-05`, `FR-06`, chức năng mở rộng `EX-04`, bộ sơ đồ UML và tổng hợp báo cáo.

| Nội dung trong tài liệu này | Vị trí ghép vào Mẫu báo cáo |
| :--- | :--- |
| Khảo sát và mô tả nghiệp vụ cửa hàng | Mục **2.1** |
| Bảng yêu cầu chức năng TV1 (`FR-03` → `FR-06`, `EX-04`) | Mục **2.3** |
| Sơ đồ Use Case tổng quan (có `EX-04`, `EX-07`) & Đặc tả `UC-02`, `UC-03` | Mục **2.6** |
| Xác định lớp phân tích & Analysis Class Diagram | Mục **3.1 – 3.2** |
| Sơ đồ tuần tự luồng Nhập hàng (`UC-03`) | Mục **3.3** |
| Design Class Diagram Sản phẩm & Tồn kho, Thiết kế nghiệp vụ & Specification Pattern | Mục **4.3 – 4.5** |
| Tích hợp Salespoint (`Catalog`, `UniqueInventory`) | Chương **5** |
| Ảnh giao diện & Bảng kiểm thử TV1 (10/10 ca) | Mục **6.3 – 6.4** |
| Gợi ý Mục lục, Danh mục hình vẽ và Danh mục bảng biểu | Trang đầu báo cáo |

---

## 1. Khảo sát và mô tả nghiệp vụ (Ghép vào Mục 2.1)

### 1.1. Hiện trạng quản lý tại cửa hàng đồ dùng thú cưng
Cửa hàng kinh doanh tại một điểm bán với ba nhóm mặt hàng chính: **thức ăn** (hạt khô, pate, bánh thưởng), **đồ chơi** và **phụ kiện** dành cho nhiều loại thú cưng khác nhau (chó, mèo, chim, cá, thú nhỏ).

Trước khi áp dụng phần mềm, cửa hàng ghi chép danh mục hàng, phiếu nhập và hóa đơn bán bằng sổ giấy hoặc bảng tính rời rạc. Cách làm này thường gặp bốn khó khăn thực tế:
1. **Dễ nhầm lẫn sản phẩm:** Nhiều mặt hàng có tên tương tự nhưng khác loại thú cưng hoặc khác quy cách khối lượng.
2. **Khó kiểm soát hạn sử dụng:** Nhóm thức ăn thú cưng có hạn dùng rõ ràng; nếu không theo dõi tập trung dễ bán nhầm hàng quá hạn.
3. **Lệch tồn kho và sai tổng tiền:** Khi bán hàng không đối chiếu kịp với số lượng còn trong kho nên dễ bán vượt tồn; việc nhập hàng không có phiếu lưu vết khiến quản lý khó kiểm tra lại.
4. **Mất lịch sử khi đổi giá hoặc ngừng bán:** Nếu sửa giá trực tiếp trên bảng tính hoặc xóa sản phẩm cũ, hóa đơn trước đó không còn giữ đúng giá bán tại thời điểm giao dịch.

### 1.2. Quy trình nghiệp vụ dự kiến trên hệ thống
Hệ thống số hóa toàn bộ vòng đời hàng hóa tại cửa hàng theo một luồng thống nhất:

1. **Chuẩn bị danh mục (`UC-02`):** Quản lý thêm sản phẩm mới vào danh mục kèm mã SKU duy nhất, nhóm hàng, loại thú cưng, khối lượng, giá bán và hạn sử dụng (bắt buộc với thức ăn). Khi một mặt hàng không còn kinh doanh, quản lý chuyển trạng thái **Ngừng bán** (không xóa dữ liệu) và có thể **Mở bán lại** khi nhập hàng trở lại.
2. **Theo dõi tồn kho & Nhập hàng (`UC-03`):** Quản lý và nhân viên cùng xem được số lượng tồn hiện tại. Khi có hàng mới về, chỉ quản lý mới được nhập thêm số lượng dương vào kho; hệ thống tự cộng tồn và lưu lại phiếu nhập có người nhập, thời gian và ghi chú.
3. **Bán hàng tại quầy (`UC-04`):** Nhân viên tìm kiếm hoặc lọc sản phẩm theo loại thú cưng và nhóm hàng (`EX-04`), lập giỏ hàng, máy chủ tự tính tiền. Trước khi chốt đơn, hệ thống tự động chặn hàng ngừng bán, hàng hết hạn và từ chối giao dịch nếu không đủ tồn kho.
4. **Tra cứu và in hóa đơn (`UC-05`, `EX-07`):** Sau khi chốt đơn, đơn hàng giữ nguyên tên và đơn giá tại lúc bán. Quản lý xem được toàn bộ đơn của cửa hàng, nhân viên chỉ xem được đơn mình bán và có thể in hoặc lưu hóa đơn PDF.

---

## 2. Yêu cầu chức năng phần TV1 (Ghép vào Mục 2.3)

### 2.1. Các chức năng bắt buộc TV1 phụ trách (`FR-03` đến `FR-06`)

| Mã | Tên yêu cầu | Mô tả chi tiết | Tác nhân | Mức độ |
| :--- | :--- | :--- | :--- | :--- |
| **FR-03** | Xem và tìm kiếm sản phẩm | Hiển thị danh mục sản phẩm kèm mã SKU, tên, nhóm hàng, loại thú cưng, khối lượng, hạn sử dụng, giá bán, tồn kho hiện tại và trạng thái. Hỗ trợ xem chi tiết và tìm kiếm theo tên hoặc mã SKU. | Quản lý, Nhân viên | Bắt buộc |
| **FR-04** | Quản lý thông tin sản phẩm | Cho phép quản lý thêm mới, chỉnh sửa thông tin sản phẩm (SKU duy nhất, giá > 0, khối lượng > 0, thức ăn có hạn dùng), chuyển **Ngừng kinh doanh** (`active = false`, không xóa cứng làm mất lịch sử đơn hàng) và **Mở bán lại** (`active = true`) khi cần. | Quản lý | Bắt buộc |
| **FR-05** | Xem tồn kho | Hiển thị số lượng tồn kho hiện tại của từng sản phẩm lấy trực tiếp từ `UniqueInventory` của Salespoint, hỗ trợ tìm nhanh theo tên hoặc mã SKU. | Quản lý, Nhân viên | Bắt buộc |
| **FR-06** | Nhập thêm hàng | Quản lý ghi nhận số lượng nhập thêm (số nguyên dương) kèm ghi chú. Hệ thống cộng dồn vào `UniqueInventory` và tự động lưu phiếu nhập `StockReceipt` (sản phẩm, số lượng, người nhập, thời gian, ghi chú) trong cùng giao dịch. | Quản lý | Bắt buộc |

### 2.2. Chức năng mở rộng TV1 phụ trách (`EX-04`)

| Mã | Tên yêu cầu | Mô tả chi tiết | Tác nhân | Mức độ |
| :--- | :--- | :--- | :--- | :--- |
| **EX-04** | Lọc sản phẩm theo loại thú cưng và nhóm sản phẩm | Cho phép lọc danh mục theo **Loại thú cưng** (Chó, Mèo, Chim, Cá, Thú nhỏ, Dùng chung), **Nhóm sản phẩm** (Thức ăn, Đồ chơi, Phụ kiện), **Trạng thái kinh doanh** và kết hợp trực tiếp với tìm kiếm từ khóa. Ví dụ: chọn *Mèo* + *Thức ăn* chỉ hiển thị thức ăn cho mèo. | Quản lý, Nhân viên | Mở rộng |

---

## 3. Mô hình Use Case (Ghép vào Mục 2.6)

### 3.1. Sơ đồ Use Case tổng quan (Mục 2.6.1)
- Nguồn PlantUML: [01-use-case.puml](so-do/01-use-case.puml)
- Ảnh chèn báo cáo: ![Sơ đồ Use Case tổng quan](so-do/01-use-case.png)

*(Sơ đồ đã cập nhật đúng 2 chức năng mở rộng chính thức của nhóm là **`EX-04`** mở rộng `UC-02`/`UC-04` và **`EX-07`** In hóa đơn mở rộng `UC-05`, thay thế hoàn toàn `EX-01` trước đây.)*

### 3.2. Đặc tả Use Case `UC-02`: Quản lý danh mục sản phẩm (Mục 2.6.3)

| Thuộc tính | Nội dung |
| :--- | :--- |
| **Mã Use Case** | `UC-02` |
| **Tác nhân chính** | Quản lý cửa hàng (`ROLE_MANAGER`) |
| **Mục tiêu** | Thêm mới, cập nhật thông tin sản phẩm, ngừng kinh doanh mà không làm mất lịch sử đơn cũ, hoặc mở bán lại sản phẩm khi kinh doanh trở lại. |
| **Tiền điều kiện** | Quản lý đã đăng nhập vào hệ thống với vai trò `ROLE_MANAGER`. |
| **Sự kiện kích hoạt** | Quản lý chọn mục **Sản phẩm** hoặc **Thêm sản phẩm** trên thanh điều hướng. |
| **Luồng sự kiện chính** | 1. Hệ thống hiển thị danh sách sản phẩm kèm số lượng tồn kho và trạng thái kinh doanh.<br>2. Quản lý có thể tìm theo tên/mã SKU hoặc lọc theo loại thú cưng, nhóm hàng, trạng thái (`EX-04`), hoặc mở trang chi tiết từng sản phẩm.<br>3. Khi chọn **Thêm sản phẩm** (hoặc **Sửa**), quản lý nhập mã SKU, tên, giá bán, nhóm hàng, loại thú cưng, khối lượng, hạn sử dụng (nếu là Thức ăn) và mô tả rồi lưu.<br>4. Hệ thống kiểm tra quyền `ROLE_MANAGER` ở máy chủ và kiểm tra tính hợp lệ (SKU không trùng, giá > 0, khối lượng > 0, Thức ăn có hạn dùng).<br>5. Hệ thống lưu `PetProduct` vào danh mục; nếu là sản phẩm mới thì tự khởi tạo tồn kho ban đầu bằng `0` trong `UniqueInventory`.<br>6. Khi cần ngừng bán sản phẩm đang kinh doanh, quản lý bấm **Ngừng bán** và xác nhận → hệ thống gọi `discontinue()` chuyển `active = false` (giữ nguyên dữ liệu cho đơn hàng cũ).<br>7. Khi cần bán lại sản phẩm đã ngừng bán, quản lý bấm **Bán lại** và xác nhận → hệ thống gọi `reactivate()` chuyển `active = true` và gỡ nhãn ngừng bán. |
| **Luồng thay thế và ngoại lệ** | **4a.** Trùng mã SKU, giá ≤ 0, khối lượng ≤ 0 hoặc nhóm Thức ăn thiếu hạn sử dụng: hệ thống giữ lại biểu mẫu, hiển thị thông báo lỗi cụ thể và không lưu.<br>**4b.** Nhân viên (`ROLE_STAFF`) gửi yêu cầu thêm/sửa/ngừng bán/bán lại trực tiếp qua đường dẫn: máy chủ từ chối với HTTP `403 Forbidden`. |
| **Hậu điều kiện** | Thành công: Danh mục sản phẩm được cập nhật chính xác; đơn hàng cũ vẫn giữ nguyên dữ liệu lịch sử. Thất bại: Dữ liệu danh mục không bị thay đổi sai lệch. |

### 3.3. Đặc tả Use Case `UC-03`: Xem tồn kho và Nhập hàng (Mục 2.6.3)

| Thuộc tính | Nội dung |
| :--- | :--- |
| **Mã Use Case** | `UC-03` |
| **Tác nhân chính** | Quản lý cửa hàng (`ROLE_MANAGER`) *(Nhân viên chỉ được xem tồn kho `FR-05`)* |
| **Mục tiêu** | Xem số lượng tồn kho hiện có, ghi nhận nhập thêm hàng vào kho và lưu vết lịch sử phiếu nhập. |
| **Tiền điều kiện** | Quản lý đã đăng nhập; sản phẩm cần nhập đã tồn tại trong danh mục. |
| **Sự kiện kích hoạt** | Quản lý mở trang **Tồn kho** hoặc **Nhập hàng** và chọn nhập thêm hàng cho một sản phẩm. |
| **Luồng sự kiện chính** | 1. Hệ thống hiển thị danh sách sản phẩm cùng số tồn kho hiện tại và tab **Lịch sử phiếu nhập**.<br>2. Quản lý chọn sản phẩm, nhập số lượng nhập thêm (`> 0`) và ghi chú lô nhập, sau đó nhấn **Xác nhận nhập kho**.<br>3. Máy chủ kiểm tra quyền `ROLE_MANAGER` và kiểm tra số lượng là số nguyên dương.<br>4. Trong cùng một giao dịch (`@Transactional`), hệ thống khóa bản ghi sản phẩm, cộng thêm số lượng vào `UniqueInventoryItem` và lưu một phiếu nhập `StockReceipt` mới.<br>5. Hệ thống chuyển về trang tồn kho, hiển thị số lượng tồn mới và thông báo mã phiếu nhập vừa tạo. |
| **Luồng thay thế và ngoại lệ** | **3a.** Chưa chọn sản phẩm hoặc số lượng nhập ≤ 0: hệ thống báo lỗi và quay lại biểu mẫu, tồn kho không thay đổi.<br>**3b.** Nhân viên (`ROLE_STAFF`) gửi yêu cầu nhập kho trực tiếp: máy chủ từ chối với HTTP `403 Forbidden`, tồn kho giữ nguyên.<br>**4a.** Có lỗi ghi cơ sở dữ liệu giữa chừng: giao dịch được hoàn tác (rollback), không tăng tồn và không sinh phiếu nhập sai. |
| **Hậu điều kiện** | Thành công: Số lượng tồn trong `UniqueInventory` tăng đúng số lượng nhập và có thêm 1 bản ghi `StockReceipt` khớp người nhập, thời gian, ghi chú. |

---

## 4. Phân tích hướng đối tượng (Ghép vào Mục 3.1, 3.2 và 3.3)

### 4.1. Xác định các lớp phân tích (Mục 3.1)

Từ các yêu cầu nghiệp vụ của cửa hàng đồ dùng thú cưng, hệ thống gồm **8 lớp khái niệm miền chính**:

| Lớp phân tích | Vai trò và trách nhiệm chính trong nghiệp vụ |
| :--- | :--- |
| **UserAccount** | Đại diện cho tài khoản nhân viên và quản lý, lưu tên đăng nhập, vai trò và trạng thái hoạt động để xác thực và phân quyền. |
| **PetProduct** | Đại diện cho từng mặt hàng đồ dùng thú cưng (mã SKU, tên, giá bán, nhóm hàng, loại thú cưng, khối lượng, hạn sử dụng, trạng thái kinh doanh); chịu trách nhiệm kiểm tra hết hạn, ngừng bán và mở bán lại. |
| **InventoryItem** | Theo dõi số lượng tồn kho hiện có của một sản phẩm cụ thể; hỗ trợ tăng tồn khi nhập hàng và giảm tồn khi hoàn tất bán hàng. |
| **StockReceipt** | Lưu vết từng lần nhập thêm hàng (sản phẩm, số lượng nhập, người nhập, thời điểm và ghi chú) phục vụ tra cứu và đối chiếu kho. |
| **Cart** | Đại diện cho giỏ hàng tạm thời của nhân viên tại quầy; chứa các món khách chọn và tính tổng tiền. |
| **CartItem** | Đại diện cho một dòng hàng trong giỏ gồm sản phẩm, số lượng chọn mua và thành tiền của dòng đó. |
| **Order** | Đại diện cho hóa đơn bán hàng đã ghi nhận gồm thời gian tạo, trạng thái đơn, nhân viên lập đơn, phương thức thanh toán và tổng tiền. |
| **OrderLine** | Lưu chi tiết từng dòng hàng thuộc đơn hàng, chốt cố định tên sản phẩm, đơn giá và số lượng tại thời điểm bán để không bị lệch khi giá danh mục thay đổi. |

### 4.2. Sơ đồ lớp phân tích — Analysis Class Diagram (Mục 3.2)
- Nguồn PlantUML: [02-lop-phan-tich.puml](so-do/02-lop-phan-tich.puml)
- Ảnh chèn báo cáo: ![Sơ đồ lớp phân tích](so-do/02-lop-phan-tich.png)

**Giải thích các mối quan hệ chính:**
- `PetProduct` `1` — `1` `InventoryItem`: Mỗi sản phẩm được theo dõi bởi đúng một bản ghi tồn kho hiện tại.
- `PetProduct` `1` — `0..*` `StockReceipt` và `UserAccount` `1` — `0..*` `StockReceipt`: Một sản phẩm có thể được nhập nhiều lần và mỗi phiếu nhập đều ghi nhận quản lý thực hiện.
- `Cart` `1` `*--` `0..*` `CartItem` và `Order` `1` `*--` `1..*` `OrderLine` (quan hệ hợp thành): Các dòng hàng thuộc chặt chẽ về một giỏ hàng hoặc một đơn hàng cụ thể.
- `OrderLine` `0..*` `-->` `1` `PetProduct`: Mỗi dòng đơn hàng tham chiếu nguồn gốc sản phẩm nhưng lưu riêng bản sao tên và đơn giá lúc bán.

### 4.3. Sơ đồ tuần tự mức phân tích — Luồng Nhập hàng `UC-03` (Mục 3.3)
- Nguồn PlantUML: [03-tuan-tu-nhap-kho.puml](so-do/03-tuan-tu-nhap-kho.puml)
- Ảnh chèn báo cáo: ![Sơ đồ tuần tự luồng nhập hàng](so-do/03-tuan-tu-nhap-kho.png)

**Mô tả luồng tương tác:** Khi Quản lý gửi biểu mẫu nhập hàng, Spring Security kiểm tra vai trò `ROLE_MANAGER` trước khi cho phép vào `InventoryController`. Sau đó `InventoryService.restock(...)` kiểm tra số lượng nguyên dương, khóa bản ghi sản phẩm, cộng số lượng mới vào `UniqueInventory` của Salespoint, lấy tên quản lý hiện tại từ `CurrentUserService` và lưu phiếu `StockReceipt`. Toàn bộ bước cộng tồn và lưu phiếu đặt trong `@Transactional` nên nếu lỗi xảy ra giữa chừng, hệ thống tự hoàn tác để dữ liệu kho và lịch sử phiếu nhập luôn khớp nhau.

---

## 5. Thiết kế hướng đối tượng phần Sản phẩm & Tồn kho (Ghép vào Mục 4.3, 4.4, 4.5 và Chương 5)

### 5.1. Sơ đồ lớp thiết kế Sản phẩm và Tồn kho (Mục 4.3)
- Nguồn PlantUML: [04-lop-thiet-ke-san-pham-ton-kho.puml](so-do/04-lop-thiet-ke-san-pham-ton-kho.puml)
- Ảnh chèn báo cáo: ![Sơ đồ lớp thiết kế Sản phẩm và Tồn kho](so-do/04-lop-thiet-ke-san-pham-ton-kho.png)

*(Sơ đồ đánh dấu rõ các lớp và giao diện tái sử dụng từ framework bằng nhãn `<<Salespoint>>`, phần còn lại là các lớp do TV1 tự thiết kế và mở rộng.)*

### 5.2. Thiết kế nghiệp vụ Sản phẩm và Tồn kho (Mục 4.4)

1. **Nghiệp vụ Quản lý sản phẩm (`org.example.catalog`):**
   - `CatalogController` chỉ nhận tham số lọc/biểu mẫu, điều hướng trang và hiển thị thông báo; không chứa logic nghiệp vụ.
   - `CatalogService` xử lý tìm kiếm/lọc đa tiêu chí qua `PetProductSpecification`, kiểm tra quy tắc dữ liệu `BR-11` (trùng SKU, giá > 0, khối lượng > 0, nhóm `FOOD` bắt buộc hạn dùng), tự khởi tạo `UniqueInventoryItem` bằng `0` khi tạo sản phẩm mới, và gọi `discontinue()` / `reactivate()` trên `PetProduct` để quản lý trạng thái bán mà không xóa cứng bản ghi.
   - `CatalogService.validateProductForSale(PetProduct)` được chia sẻ cho phân hệ bán hàng (TV2) để thống nhất quy tắc chặn hàng ngừng bán (`BR-02`) và thức ăn hết hạn (`BR-03`).

2. **Nghiệp vụ Quản lý tồn kho và Nhập hàng (`org.example.inventory`):**
   - `InventoryController` cung cấp trang xem tồn kho + lịch sử phiếu nhập (`/inventory`) và biểu mẫu nhập hàng (`/inventory/restock`, khóa chỉ cho `ROLE_MANAGER`).
   - `InventoryService` đọc tồn kho hiện có qua `UniqueInventory<UniqueInventoryItem>`, thực hiện `restock(...)` trong `@Transactional` kèm khóa sản phẩm (`findForStockUpdate`) để cộng tồn và ghi `StockReceipt` đồng thời.
   - `InventoryService.validateStockForCart(Cart)` và `lockProductForStockUpdate(ProductIdentifier)` được cung cấp cho TV2 dùng trong luồng thanh toán để tránh bán vượt tồn (`BR-05`, `BR-06`) và hỗ trợ xử lý bán đồng thời.

### 5.3. Mẫu thiết kế áp dụng ở phần TV1 — Specification Pattern (Mục 4.5)

| Nội dung | Mô tả |
| :--- | :--- |
| **Tên mẫu thiết kế** | **Specification Pattern** (thông qua `Spring Data JPA Specification`) |
| **Vấn đề cần giải quyết** | Màn hình danh mục cần kết hợp đồng thời nhiều điều kiện tìm kiếm và lọc tùy chọn: từ khóa (tên hoặc SKU), nhóm sản phẩm, loại thú cưng (`EX-04`) và trạng thái kinh doanh. Nếu viết từng hàm truy vấn riêng cho từng tổ hợp điều kiện sẽ sinh ra nhiều phương thức trùng lặp và khó bảo trì. |
| **Lý do lựa chọn** | Cho phép tách mỗi tiêu chí lọc thành một điều kiện độc lập, gọn dễ đọc và ghép linh hoạt với nhau; nếu một tiêu chí không được người dùng chọn thì tự động bỏ qua. |
| **Các lớp tham gia** | `PetProductSpecification` (định nghĩa từng tiêu chí `matchesKeyword`, `hasCategory`, `hasPetType`, `hasActive`), `PetProductCatalog` (kế thừa `JpaSpecificationExecutor<PetProduct>`), `CatalogService` (ghép các tiêu chí trong `searchProducts(...)`). |
| **Vị trí trong mã nguồn** | `org.example.catalog.PetProductSpecification`, `org.example.catalog.PetProductCatalog`, `org.example.catalog.CatalogService`. |

### 5.4. Phần tích hợp Salespoint của TV1 (Gửi ghép vào Chương 5)

| Mô-đun Salespoint | Lớp tái sử dụng từ Salespoint | Lớp TV1 mở rộng / bổ sung | Lý do mở rộng |
| :--- | :--- | :--- | :--- |
| **Catalog** | `Product`, `Catalog<T>`, `ProductIdentifier`, `Metric` | `PetProduct`, `PetProductCatalog`, `PetProductSpecification`, `CatalogService`, `CatalogController` | `Product` mặc định chưa có mã SKU, loại thú cưng, nhóm hàng, khối lượng, hạn sử dụng và cờ ngừng/mở bán lại (`active`). |
| **Inventory** | `UniqueInventory<UniqueInventoryItem>`, `UniqueInventoryItem`, `Quantity` | `StockReceipt`, `StockReceiptRepository`, `InventoryService`, `InventoryController`, `InsufficientStockException` | `UniqueInventory` chỉ lưu số tồn hiện tại, chưa lưu lịch sử từng phiếu nhập (`FR-06`, `BR-12`) và chưa báo chi tiết dòng hàng thiếu tồn cho cả giỏ (`BR-06`). |

---

## 6. Giao diện và Kiểm thử phần TV1 (Ghép vào Mục 6.3 và Mục 6.4)

### 6.1. Danh sách ảnh giao diện TV1 cần chèn vào Mục 6.3
Lưu ảnh vào thư mục `docs/tv1work/minh-chung/` để chèn vào Mục 6.3 của báo cáo:
1. `MC-TV1-01-danh-muc-san-pham.png` — Danh sách sản phẩm có nút **Ngừng bán** (trạng thái Đang bán) và **Bán lại** màu xanh (trạng thái Ngừng bán).
2. `MC-TV1-02-loc-ex04-meo-thuc-an.png` — Kết quả lọc `EX-04`: chọn **Mèo** + **Thức ăn** (chỉ hiển thị thức ăn cho mèo) và trường hợp lọc không có kết quả.
3. `MC-TV1-03-them-sua-san-pham-va-loi.png` — Trang thêm/sửa sản phẩm và thông báo lỗi khi trùng SKU / giá ≤ 0 / thiếu hạn dùng.
4. `MC-TV1-04-chi-tiet-san-pham.png` — Trang chi tiết sản phẩm `CAT-01` hiển thị đầy đủ thuộc tính và lịch sử nhập kho.
5. `MC-TV1-05-ton-kho-sau-nhap.png` — Tồn kho `CAT-01` tăng từ `2` lên `12` sau khi quản lý nhập thêm `10` gói kèm thông báo phiếu `#PN-2`.
6. `MC-TV1-06-lich-su-phieu-nhap.png` — Tab **Lịch sử phiếu nhập** (`StockReceipt`) hiển thị mã phiếu, số lượng `+10`, người nhập `manager`, thời gian và ghi chú.

### 6.2. Bảng các ca kiểm thử tự động của TV1 (Ghép vào Mục 6.4 — 10/10 ca Đạt)

Các ca kiểm thử nằm trong `CatalogManagementTest` (**6 ca**) và `InventoryManagementTest` (**4 ca**), chạy bằng JUnit 5 + Spring Boot Test + MockMvc trong đợt kiểm thử tích hợp tổng **61/61 ca Đạt (0 lỗi, 0 bỏ qua)**:

| Mã | Chức năng / Quy tắc | Tên phương thức kiểm thử | Dữ liệu đầu vào & thao tác | Kết quả mong đợi | Kết quả thực tế | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| **TV1-01** | `FR-03` Xem, tìm kiếm & chi tiết sản phẩm | `CatalogManagementTest.bothRolesCanSearchBySkuAndNameAndFilterByPetTypeAndCategory` | `STAFF` và `MANAGER` tìm `CAT-01`, tìm `KHONG-TON-TAI`, xem trang chi tiết `/products/{id}`. | Tìm đúng `CAT-01`, báo không tìm thấy với từ khóa sai, mở được trang chi tiết có giá `50.000`. | Đúng như mong đợi | **Đạt** |
| **TV1-02** | `EX-04` Lọc theo loại thú cưng, nhóm hàng & từ khóa | `CatalogManagementTest.filterProductsByPetTypeCategoryAndKeywordForEx04` | Lọc `petType=CAT` + `category=FOOD`; kết hợp thêm `keyword=CAT-01`; lọc tổ hợp rỗng `FISH` + `TOY`. | Chỉ trả thức ăn cho mèo; kết hợp từ khóa chỉ trả `CAT-01`; tổ hợp rỗng hiển thị thông báo không có sản phẩm. | Đúng như mong đợi | **Đạt** |
| **TV1-03** | `FR-04`, `BR-08` Thêm, sửa, ngừng bán & mở bán lại | `CatalogManagementTest.managerCanCreateUpdateAndDiscontinueProductWithoutDeletingIt` | `MANAGER` tạo `CAT-99`, sửa tên/giá `42.000`, gọi `/deactivate` rồi gọi `/reactivate`. | Tạo mới kèm tồn `0`; sửa thành công; ngừng bán giữ bản ghi (`active=false`, gắn `DISCONTINUED`); mở bán lại chuyển `active=true`, gỡ `DISCONTINUED` và cho phép bán lại. | Đúng như mong đợi | **Đạt** |
| **TV1-04** | `FR-04`, `BR-11` Từ chối dữ liệu sản phẩm không hợp lệ | `CatalogManagementTest.invalidProductInputIsRejectedAndDoesNotCorruptCatalog` | `MANAGER` gửi SKU trùng `CAT-01`, giá `0`, khối lượng `-10`, nhóm `FOOD` thiếu hạn sử dụng. | Tất cả bị từ chối kèm thông báo lỗi rõ ràng; tổng số sản phẩm trong DB không đổi. | Đúng như mong đợi | **Đạt** |
| **TV1-05** | `BR-03` Chặn thức ăn hết hạn & tương thích Salespoint | `CatalogManagementTest.expiredFoodFailsSaleValidationAndSalespointCatalogSeesPetProducts` | Kiểm tra mã `CAT-EXP-01` đã quá hạn và truy vấn qua `Catalog<Product>` của Salespoint. | `isExpired() = true`, `validateProductForSale` ném `CatalogValidationException`; `Catalog<Product>` đọc được `PetProduct`. | Đúng như mong đợi | **Đạt** |
| **TV1-06** | `FR-02`, `BR-09` Phân quyền quản lý sản phẩm | `CatalogManagementTest.staffCannotManageProducts` | `STAFF` gọi `GET /products/new`, `POST /products`, `/deactivate`, `/reactivate` kèm CSRF hợp lệ. | Máy chủ chặn toàn bộ với HTTP `403 Forbidden`; trạng thái sản phẩm ngừng bán không đổi. | Đúng như mong đợi | **Đạt** |
| **TV1-07** | `FR-05`, `FR-06`, `BR-12` Nhập hàng & lưu phiếu nhập | `InventoryManagementTest.managerRestocksCat01From2To12AndSavesReceipt` | `MANAGER` xem `/inventory` (`CAT-01` tồn `2`), gửi `POST /inventory/restock` với số lượng `10` và ghi chú. | Tồn kho `UniqueInventory` tăng từ `2` lên `12`; lưu thêm 1 `StockReceipt` đúng SKU, `+10`, `manager` và ghi chú. | Đúng như mong đợi | **Đạt** |
| **TV1-08** | `FR-06`, `BR-01` Từ chối số lượng nhập không dương | `InventoryManagementTest.negativeOrZeroRestockQuantityIsRejectedAndLeavesStockUnchanged` | `MANAGER` gửi nhập kho với số lượng `0` và `-5`. | Chuyển hướng về form nhập kèm thông báo lỗi; tồn kho và số phiếu nhập giữ nguyên. | Đúng như mong đợi | **Đạt** |
| **TV1-09** | `FR-05`, `FR-02`, `BR-09` Phân quyền xem tồn & nhập hàng | `InventoryManagementTest.staffCanViewInventoryButCannotRestock` | `STAFF` mở `GET /inventory`, sau đó thử gọi `GET/POST /inventory/restock`. | Xem được tồn kho (`200 OK`); mọi yêu cầu nhập hàng trả về `403 Forbidden`, tồn kho không đổi. | Đúng như mong đợi | **Đạt** |
| **TV1-10** | `BR-02`, `BR-03`, `BR-05`, `BR-06` Kiểm tra tồn kho & điều kiện bán cho giỏ hàng | `InventoryManagementTest.validateStockForCartEnforcesStockActiveAndExpiryRules` | Gọi `validateStockForCart` với giỏ hợp lệ (`2`), vượt tồn (`10` khi còn `2`), hàng hết hạn và hàng ngừng bán. | Giỏ hợp lệ đi qua; vượt tồn ném `InsufficientStockException` nêu rõ còn `2`/yêu cầu `10`; hàng hết hạn và ngừng bán bị từ chối. | Đúng như mong đợi | **Đạt** |

---

## 7. Gợi ý Mục lục, Danh mục hình vẽ & Danh mục bảng biểu (Hỗ trợ hoàn thiện báo cáo Word)

Khi hoàn thiện file Word cuối cùng, chọn **References → Table of Contents / Insert Table of Figures** (nhớ bấm `Update Field` trước khi xuất PDF) để đảm bảo đánh số tự động khớp trang:

- **Danh mục hình vẽ chính cần có trong báo cáo:**
  - Hình 2.1: Sơ đồ Use Case tổng quan hệ thống (`01-use-case.png`)
  - Hình 3.1: Sơ đồ lớp phân tích — Analysis Class Diagram (`02-lop-phan-tich.png`)
  - Hình 3.2: Sơ đồ tuần tự luồng bán hàng tại quầy `UC-04` (`docs/tv2work/so-do/UC-04-ban-hang.png`)
  - Hình 3.3: Sơ đồ tuần tự luồng nhập hàng vào kho `UC-03` (`03-tuan-tu-nhap-kho.png`)
  - Hình 3.4: Sơ đồ trạng thái vòng đời đơn hàng (`docs/tv3work/so-do/01-trang-thai.png`)
  - Hình 4.1: Sơ đồ thành phần và phụ thuộc Salespoint (`docs/tv3work/so-do/02-thanh-phan.png`)
  - Hình 4.2: Sơ đồ lớp thiết kế Sản phẩm và Tồn kho (`04-lop-thiet-ke-san-pham-ton-kho.png`)
  - Hình 4.3: Sơ đồ lớp thiết kế Giỏ hàng và Thanh toán (`docs/tv2work/so-do/UC-04-lop-thiet-ke.png`)
  - Hình 4.4: Sơ đồ lớp thiết kế Tài khoản và Đơn hàng (`docs/tv3work/so-do/03-lop-thiet-ke.png`)
  - Hình 4.5: Mô hình dữ liệu logic của cửa hàng (`docs/tv3work/so-do/04-du-lieu.png`)
  - Hình 6.1 – 6.x: Ảnh giao diện các chức năng chính (Đăng nhập, Sản phẩm & `EX-04`, Tồn kho & Nhập hàng, Giỏ hàng & Thanh toán, Lịch sử đơn hàng & In hóa đơn `EX-07`)
- **Danh mục bảng biểu chính:** Bảng công nghệ sử dụng (1.5), Bảng tác nhân (2.2), Bảng yêu cầu chức năng (2.3), Bảng quy tắc nghiệp vụ (2.5), Danh sách & Đặc tả Use Case (2.6), Bảng lớp phân tích (3.1), Bảng mẫu thiết kế (4.5), Bảng mô-đun Salespoint (5.2), Bảng môi trường (6.1), Bảng trường hợp & kết quả kiểm thử (6.4), Bảng phân công & tài khoản demo (Phụ lục B–C).

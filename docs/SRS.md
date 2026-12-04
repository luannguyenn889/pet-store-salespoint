# ĐẶC TẢ YÊU CẦU PHẦN MỀM (SRS)
## Hệ thống Quản lý Bán hàng Cửa hàng Đồ dùng Thú cưng (Pet Shop Salespoint)

| Thông tin | Chi tiết |
| :--- | :--- |
| **Học phần** | Phát triển phần mềm hướng đối tượng (OOSE) |
| **Đề tài** | Số 11 — Quản lý cửa hàng đồ dùng thú cưng |
| **Công nghệ cốt lõi** | Java 21, Spring Boot 3.3.4, Salespoint Framework 10.0.0, Spring Data JPA (Hibernate), MySQL (JDBC), Thymeleaf |
| **Phiên bản tài liệu** | 1.0 |

---

## 1. Giới thiệu & Bối cảnh bài toán

### 1.1 Bối cảnh (Đề tài số 11)
Một cửa hàng kinh doanh đồ dùng thú cưng bán đa dạng các nhóm sản phẩm gồm **thức ăn** (hạt khô, pate, bánh thưởng), **đồ chơi** (bóng, cần câu mèo, đồ gặm), và **phụ kiện** (vòng cổ, dây dắt, chuồng, cát vệ sinh, sữa tắm).

Hiện tại, cửa hàng đang quản lý danh mục sản phẩm, tồn kho, nhập hàng và lập hóa đơn bán hàng bằng sổ sách hoặc bảng tính rời rạc, dễ gây sai sót khi:
- Nhầm lẫn sản phẩm dành cho các loại thú cưng khác nhau (chó, mèo, chim, cá, hamster...).
- Không kiểm soát được trọng lượng quy cách và hạn sử dụng (đặc biệt với nhóm thức ăn thú cưng).
- Bán vượt quá số lượng tồn kho thực tế hoặc tính nhầm tổng tiền đơn hàng.
- Khó tra cứu lại lịch sử hóa đơn và thông tin giá tại thời điểm bán.

### 1.2 Mục tiêu hệ thống
Xây dựng ứng dụng web quản lý bán hàng hướng đối tượng trên nền **Salespoint Framework**, đáp ứng đầy đủ quy trình nghiệp vụ bán hàng tại quầy (PoS) và quản lý cửa hàng:
- Tận dụng đúng các module nền tảng của Salespoint (`Catalog`, `Inventory`, `Orders`, `User Accounts`).
- Mở rộng mô hình miền nghiệp vụ phù hợp đặc thù cửa hàng đồ dùng thú cưng (`PetProduct` có loại thú cưng, danh mục sản phẩm, trọng lượng, hạn sử dụng, mã SKU, trạng thái kinh doanh).
- Lưu trữ bền vững trên **MySQL** thông qua **JPA / Hibernate** và **MySQL JDBC**.
- Giao diện web trực quan bằng **Thymeleaf**, phân quyền chặt chẽ phía máy chủ.

---

## 2. Phạm vi hệ thống, Giả định & Giới hạn

### 2.1 Phạm vi bắt buộc
Hệ thống phải hỗ trợ đầy đủ:
1. Quản lý tài khoản, đăng nhập/đăng xuất và phân quyền giữa **Quản lý cửa hàng** và **Nhân viên bán hàng**.
2. Quản lý danh mục sản phẩm đồ dùng thú cưng (thêm, sửa, ngừng kinh doanh; tìm kiếm theo tên/mã và thuộc tính đặc thù).
3. Theo dõi số lượng tồn kho và ghi nhận lịch sử nhập hàng.
4. Lập giỏ hàng, cập nhật số lượng, tính thành tiền và tổng tiền tự động.
5. Xác nhận thanh toán (mô phỏng), kiểm tra tồn kho nghiêm ngặt, lưu đơn hàng (giữ nguyên đơn giá tại thời điểm bán) và cập nhật tồn kho an toàn giao dịch.
6. Tra cứu lịch sử đơn hàng theo phân quyền.
7. Lưu trữ dữ liệu bền vững trên MySQL và có dữ liệu mẫu khởi tạo sẵn để demo.

### 2.2 Giả định
- Hệ thống phục vụ **một cửa hàng / một điểm bán** duy nhất.
- Đơn vị tiền tệ thống nhất là **VND** (hoặc USD cấu hình nhất quán qua `javax.money.Monetary` của Salespoint).
- Thanh toán sử dụng phương thức mô phỏng (`Cash` / chuyển khoản mô phỏng), không tích hợp cổng thanh toán bên thứ ba.
- Dữ liệu được lưu bền vững trên MySQL cục bộ (`petshop_salespoint`).
- Hệ thống có bộ dữ liệu mẫu (`DataInitializer`) tự động nạp khi cơ sở dữ liệu trống để phục vụ kiểm thử và trình diễn.
- Hạn sử dụng (`expiryDate`) là bắt buộc đối với nhóm **Thức ăn (`FOOD`)** và có thể để trống (`null`) đối với **Đồ chơi (`TOY`)** và **Phụ kiện (`ACCESSORY`)**.

### 2.3 Giới hạn phạm vi (Ngoài phạm vi đồ án)
- Không tích hợp hệ thống kế toán tổng hợp đầy đủ.
- Không quản lý nhà cung cấp, quy trình đặt hàng nhập kho từ nhà cung cấp, hay vận chuyển giao hàng.
- Không đồng bộ dữ liệu với hệ thống bên ngoài hoặc quản lý đa chi nhánh.
- Không xây dựng ứng dụng di động riêng hay kiến trúc microservices.

---

## 3. Tác nhân và Phân quyền

| Tác nhân | Role trong Salespoint | Trách nhiệm chính |
| :--- | :--- | :--- |
| **Quản lý cửa hàng** | `ROLE_MANAGER` | Toàn quyền quản lý danh mục sản phẩm (thêm, sửa, ngừng kinh doanh), xem và nhập tồn kho (ghi nhận phiếu nhập), xem toàn bộ lịch sử đơn hàng của cửa hàng, xem thống kê/lọc sản phẩm. |
| **Nhân viên bán hàng** | `ROLE_STAFF` | Xem và tìm kiếm/lọc sản phẩm, xem tồn kho hiện tại, tạo và cập nhật giỏ hàng, xác nhận bán hàng, tra cứu đơn hàng do mình thực hiện (hoặc theo phạm vi được cấp phép). |

> **Nguyên tắc bảo mật:** Phân quyền được kiểm tra ở tầng Controller/Service bằng Spring Security (`@PreAuthorize("hasRole('MANAGER')")`, `@PreAuthorize("hasAnyRole('STAFF', 'MANAGER')")`). Giao diện Thymeleaf sử dụng `sec:authorize` chỉ để ẩn/hiện menu phù hợp, **không thay thế** kiểm tra phía máy chủ.

---

## 4. Yêu cầu chức năng (Functional Requirements)

### 4.1 Yêu cầu bắt buộc (FR-01 đến FR-12)

| Mã | Tên chức năng | Mô tả chi tiết (gắn với đề tài 11) | Vai trò |
| :--- | :--- | :--- | :--- |
| **FR-01** | Đăng nhập và đăng xuất | Người dùng đăng nhập bằng tên đăng nhập và mật khẩu; đăng xuất an toàn và hủy phiên làm việc. | Tất cả |
| **FR-02** | Phân quyền | Phân biệt `MANAGER` và `STAFF`. Kiểm tra quyền bắt buộc ở phía máy chủ; trả về HTTP 403 khi truy cập trái phép. | Hệ thống |
| **FR-03** | Xem và tìm kiếm sản phẩm | Xem danh sách sản phẩm đồ dùng thú cưng (mã SKU, tên, nhóm hàng, loại thú cưng, trọng lượng, hạn sử dụng, giá bán, tồn kho, trạng thái). Tìm kiếm theo tên hoặc mã sản phẩm. | `MANAGER`, `STAFF` |
| **FR-04** | Quản lý thông tin sản phẩm | Thêm mới, cập nhật thông tin sản phẩm (mã SKU, tên, giá bán, nhóm sản phẩm `FOOD/TOY/ACCESSORY`, loại thú cưng `DOG/CAT/BIRD/FISH/SMALL_PET/ALL`, trọng lượng, hạn sử dụng) và **ngừng kinh doanh** (`active = false`). **Không xóa cứng** sản phẩm đã từng xuất hiện trong đơn hàng để bảo toàn lịch sử giao dịch. | `MANAGER` |
| **FR-05** | Xem tồn kho | Hiển thị số lượng tồn kho hiện tại của từng sản phẩm (đọc từ `UniqueInventory` của Salespoint). | `MANAGER`, `STAFF` |
| **FR-06** | Nhập thêm hàng | Quản lý ghi nhận số lượng nhập kho (số nguyên dương) kèm ghi chú/lô nhập. Hệ thống cộng dồn vào `UniqueInventory` và lưu bản ghi lịch sử nhập hàng (`StockReceipt`) để tra cứu lại sau này. | `MANAGER` |
| **FR-07** | Tạo và cập nhật giỏ hàng | Nhân viên tạo giỏ hàng (`Cart` của Salespoint), thêm sản phẩm đang kinh doanh vào giỏ, tăng/giảm số lượng, xóa từng dòng hoặc làm trống giỏ hàng. | `STAFF`, `MANAGER` |
| **FR-08** | Tính tiền | Tự động tính thành tiền từng dòng (`đơn giá × số lượng`) và tổng tiền giỏ hàng hoàn toàn ở phía máy chủ thông qua `Cart.getTotal()`. | `STAFF`, `MANAGER` |
| **FR-09** | Xác nhận bán hàng | Chọn phương thức thanh toán mô phỏng (Tiền mặt / Chuyển khoản mô phỏng) và xác nhận. Hệ thống kiểm tra hợp lệ toàn bộ giỏ hàng, trạng thái sản phẩm, hạn sử dụng (nếu có) và tồn kho trước khi hoàn tất. | `STAFF`, `MANAGER` |
| **FR-10** | Lưu đơn hàng | Khi giao dịch hợp lệ, tạo và lưu `Order` (Salespoint) kèm các `OrderLine` (lưu cố định số lượng và đơn giá tại thời điểm bán), trạng thái đơn `COMPLETED`, người thực hiện và thời gian giao dịch. | `STAFF`, `MANAGER` |
| **FR-11** | Cập nhật tồn kho | Giảm số lượng tồn kho tương ứng trong cùng transaction khi đơn hàng hoàn tất thành công. Tuyệt đối **không giảm tồn kho** nếu giao dịch thất bại hoặc chưa hoàn tất. | Hệ thống |
| **FR-12** | Tra cứu lịch sử đơn hàng | Xem danh sách và chi tiết đơn hàng đã bán (mã đơn, ngày bán, nhân viên bán, phương thức thanh toán, các dòng hàng với giá tại thời điểm bán, tổng tiền). `MANAGER` xem toàn bộ; `STAFF` chỉ xem đơn hàng do mình tạo. | `MANAGER`, `STAFF` |

### 4.2 Yêu cầu mở rộng (Triển khai sau khi hoàn thiện MVP FR-01 → FR-12)

| Mã | Tên chức năng | Mô tả chi tiết |
| :--- | :--- | :--- |
| **EX-04** *(Ưu tiên theo đề tài 11)* | Lọc sản phẩm theo loại thú cưng & thuộc tính | Lọc danh mục theo **Loại thú cưng** (`Chó`, `Mèo`, `Chim`, `Cá`, `Thú nhỏ`, `Dùng chung`) và **Nhóm sản phẩm** (`Thức ăn`, `Đồ chơi`, `Phụ kiện`), kết hợp tìm kiếm theo từ khóa. |
| **EX-01** *(Tùy chọn)* | Lọc theo khoảng tồn kho / Cảnh báo sắp hết hàng | Lọc sản phẩm có tồn kho thấp (ví dụ `<= 5`) hoặc sản phẩm thức ăn sắp hết hạn sử dụng. |

---

## 5. Quy tắc nghiệp vụ (Business Rules)

Bảng sau xác định rõ quy tắc nghiệp vụ và ranh giới trách nhiệm giữa **Salespoint Framework** và **Mã nguồn nhóm tự xây dựng**:

| Mã | Quy tắc nghiệp vụ | Salespoint đảm nhiệm | Nhóm tự xây dựng |
| :--- | :--- | :--- | :--- |
| **BR-01** | Số lượng sản phẩm trong giỏ hàng và số lượng nhập kho phải là số nguyên dương (`> 0`). | `Quantity` kiểm tra giá trị không âm. | Validate ở tầng Service & DTO (`@Positive`, kiểm tra `quantity > 0`), từ chối giá trị `<= 0` với thông báo rõ ràng. |
| **BR-02** | Giỏ hàng không được chứa sản phẩm đã ngừng kinh doanh (`active = false`). | Không có sẵn cờ ngừng kinh doanh. | Kiểm tra `product.isActive()` khi thêm vào giỏ và kiểm tra lại lần cuối lúc xác nhận thanh toán. |
| **BR-03** | Giá bán (`> 0`), trọng lượng (`> 0`), và hạn sử dụng (với nhóm `FOOD` không được đã hết hạn khi bán) phải hợp lệ. | `MonetaryAmount` hỗ trợ kiểu tiền tệ. | Validate giá bán, trọng lượng, và cảnh báo/chặn bán thức ăn đã hết hạn ở tầng Service. |
| **BR-04** | Tổng tiền đơn hàng luôn được tính lại từ các dòng hàng phía server, không tin tưởng dữ liệu từ trình duyệt. | `Cart.getTotal()` và `Order.getTotal()` tự tính từ `CartItem`/`OrderLine`. | Không nhận tham số `totalPrice` từ form client; luôn lấy từ `Cart` / `Order` trên server. |
| **BR-05** | Kiểm tra tồn kho trước khi hoàn tất bán hàng; nếu tồn kho không đủ, từ chối giao dịch và thông báo rõ sản phẩm nào thiếu. | `UniqueInventory.findByProduct()` cung cấp số lượng tồn; `OrderManagement` + `InventoryOrderEventListener` hỗ trợ trừ kho. | Viết `CheckoutService` kiểm tra tồn kho toàn bộ các dòng hàng trước khi tạo/hoàn tất đơn; ném `InsufficientStockException` nếu thiếu bất kỳ dòng nào. |
| **BR-06** | Chỉ cập nhật (trừ) tồn kho khi giao dịch hoàn tất thành công; nếu lỗi giữa chừng phải rollback toàn bộ. | Cơ chế hoàn tất đơn của `OrderManagement`. | Đặt luồng thanh toán trong `@Transactional` để đảm bảo tính nguyên tử (atomicity): lỗi ở bước nào đều rollback, không trừ kho sai. |
| **BR-07** | Đơn hàng đã ghi nhận phải giữ nguyên đơn giá và thông tin sản phẩm tại thời điểm bán, kể cả khi sau này quản lý đổi giá hoặc ngừng bán sản phẩm. | `OrderLine` của Salespoint lưu snapshot tên sản phẩm, đơn giá và số lượng tại thời điểm tạo đơn. | Ngăn xóa cứng `PetProduct` (chỉ chuyển `active = false`) để tránh lỗi khóa ngoại và giữ nguyên toàn vẹn lịch sử. |
| **BR-08** | Sản phẩm ngừng kinh doanh không hiển thị trong danh sách bán hàng của nhân viên (hoặc hiển thị nhãn ngừng bán và không cho thêm vào giỏ). | `Catalog` lưu trữ sản phẩm. | Truy vấn riêng `findByActiveTrue()` cho luồng bán hàng; quản lý vẫn xem được tất cả sản phẩm để quản trị. |
| **BR-09** | Phân quyền chặt chẽ cho quản lý sản phẩm, nhập hàng và tra cứu đơn hàng. | `UserAccount`, `Role`, tích hợp Spring Security. | Cấu hình `SecurityFilterChain`, gắn `@PreAuthorize` trên Controller/Service và lọc lịch sử đơn hàng theo `UserAccount` hiện tại nếu là `STAFF`. |
| **BR-10** | Mỗi lần nhập hàng phải lưu lại lịch sử nhập (thời gian, người nhập, sản phẩm, số lượng, ghi chú). | `UniqueInventory` chỉ lưu số tồn hiện tại, không lưu lịch sử phiếu nhập. | Tự xây dựng entity `StockReceipt` và `StockReceiptRepository` để lưu vết nhập kho. |

---

## 6. Yêu cầu phi chức năng (Non-Functional Requirements)

| Mã | Nhóm | Yêu cầu chi tiết |
| :--- | :--- | :--- |
| **NFR-01** | Khả năng sử dụng | Giao diện Thymeleaf gọn gàng, tiếng Việt rõ ràng, thông báo lỗi/thành công dễ hiểu; nhân viên có thể thực hiện giao dịch bán hàng trong ≤ 5 thao tác. |
| **NFR-02** | Bảo mật mật khẩu | Mật khẩu người dùng được mã hóa bằng `PasswordEncoder` (BCrypt) thông qua `UserAccountManagement` của Salespoint; tuyệt đối không lưu plain-text. |
| **NFR-03** | Bảo mật phân quyền | Kiểm tra quyền truy cập ở tầng Controller/Service (`@PreAuthorize`, `HttpSecurity`), không chỉ ẩn nút trên giao diện HTML. |
| **NFR-04** | Bền vững dữ liệu | Dữ liệu lưu trong MySQL (`petshop_salespoint`), giữ nguyên sau khi tắt và khởi động lại ứng dụng. |
| **NFR-05** | Kiến trúc & Bảo trì | Mã nguồn chia package rõ ràng theo tính năng/tầng (`catalog`, `inventory`, `order`, `user`, `config`), tách biệt Controller – Service – Repository – Domain. |
| **NFR-06** | Khả năng cài đặt | Có `README.md` hướng dẫn chi tiết cách cấu hình MySQL, build và chạy bằng Maven trên Java 21. |
| **NFR-07** | Khả năng kiểm thử | Có bộ kiểm thử tự động (JUnit 5 + Spring Boot Test + MockMvc) kiểm chứng toàn bộ các quy tắc nghiệp vụ cốt lõi (tính tiền, validate số lượng, thiếu tồn kho, trừ kho thành công/thất bại, phân quyền). |

---

## 7. Mô hình Use Case

### 7.1 Sơ đồ Use Case tổng quan

```mermaid
flowchart LR
    Staff([Nhân viên bán hàng])
    Manager([Quản lý cửa hàng])

    subgraph System["Hệ thống Quản lý Bán hàng Đồ dùng Thú cưng"]
        UC1(Đăng nhập / Đăng xuất)
        UC2(Xem, tìm kiếm & lọc sản phẩm theo thú cưng)
        UC3(Xem tồn kho)
        UC4(Quản lý giỏ hàng & tính tiền)
        UC5(Xác nhận bán hàng & thanh toán)
        UC6(Tra cứu lịch sử đơn hàng)
        UC7(Quản lý sản phẩm: Thêm/Sửa/Ngừng bán)
        UC8(Nhập hàng & xem lịch sử nhập)
    end

    Staff --> UC1
    Staff --> UC2
    Staff --> UC3
    Staff --> UC4
    Staff --> UC5
    Staff --> UC6

    Manager --> UC1
    Manager --> UC2
    Manager --> UC3
    Manager --> UC6
    Manager --> UC7
    Manager --> UC8
```

### 7.2 Đặc tả chi tiết Use Case bắt buộc

#### UC-05: Thực hiện giao dịch bán hàng (Luồng bán hàng chính)
- **Tác nhân chính:** Nhân viên bán hàng (`STAFF`) hoặc Quản lý (`MANAGER`).
- **Tiền điều kiện:** Người dùng đã đăng nhập thành công; cửa hàng có sản phẩm đang kinh doanh và còn tồn kho.
- **Luồng sự kiện chính:**
  1. Nhân viên tìm kiếm hoặc lọc sản phẩm theo tên, mã SKU hoặc loại thú cưng (`DOG`, `CAT`, ...).
  2. Nhân viên chọn sản phẩm và nhập số lượng muốn mua (> 0), nhấn **Thêm vào giỏ**.
  3. Hệ thống kiểm tra sản phẩm còn kinh doanh (`active = true`), số lượng hợp lệ (> 0) và thêm vào `Cart`, đồng thời tính lại thành tiền từng dòng và tổng tiền.
  4. Nhân viên có thể điều chỉnh số lượng hoặc xóa bớt sản phẩm trong giỏ.
  5. Nhân viên chọn phương thức thanh toán mô phỏng (Tiền mặt / Chuyển khoản) và nhấn **Xác nhận thanh toán**.
  6. Hệ thống kiểm tra lại trạng thái kinh doanh và số lượng tồn kho trong `UniqueInventory` cho tất cả các dòng hàng trong giỏ.
  7. Tồn kho đủ: hệ thống tạo `Order`, gắn các `OrderLine` (lưu giá tại thời điểm bán), đánh dấu thanh toán & hoàn tất đơn, trừ số lượng tương ứng trong `UniqueInventory` (trong cùng `@Transactional`).
  8. Hệ thống làm trống giỏ hàng và hiển thị trang hóa đơn/kết quả giao dịch thành công.
- **Luồng ngoại lệ:**
  - **E1 (Số lượng không hợp lệ):** Số lượng ≤ 0 hoặc không phải số nguyên → Hệ thống từ chối cập nhật giỏ và hiển thị thông báo lỗi.
  - **E2 (Sản phẩm ngừng kinh doanh):** Sản phẩm vừa bị quản lý ngừng bán → Hệ thống không cho thanh toán, thông báo tên sản phẩm đã ngừng kinh doanh.
  - **E3 (Không đủ tồn kho):** Bất kỳ sản phẩm nào có `số lượng mua > tồn kho hiện tại` → Hệ thống hủy thao tác thanh toán, **không tạo đơn hàng**, **không trừ tồn kho**, giữ nguyên giỏ hàng và hiển thị thông báo chi tiết sản phẩm bị thiếu hàng.
- **Hậu điều kiện:** Đơn hàng được lưu bền vững trong MySQL, tồn kho giảm đúng bằng số lượng đã bán; nếu lỗi, dữ liệu đơn hàng và tồn kho giữ nguyên như trước giao dịch.

#### UC-08: Nhập thêm hàng vào kho (Luồng quản lý)
- **Tác nhân chính:** Quản lý cửa hàng (`MANAGER`).
- **Tiền điều kiện:** Người dùng đã đăng nhập với vai trò `ROLE_MANAGER`; sản phẩm đã tồn tại trong danh mục.
- **Luồng sự kiện chính:**
  1. Quản lý mở trang **Quản lý tồn kho**, xem số lượng tồn hiện tại của các sản phẩm.
  2. Quản lý chọn một sản phẩm, nhập số lượng nhập thêm (`quantity > 0`) và ghi chú (ví dụ: số lô, nguồn nhập).
  3. Hệ thống kiểm tra quyền `ROLE_MANAGER` ở phía server và kiểm tra số lượng là số nguyên dương.
  4. Trong cùng một transaction, hệ thống cập nhật tăng số lượng trong `UniqueInventory` và lưu một bản ghi `StockReceipt` (sản phẩm, số lượng nhập, người nhập, thời điểm nhập, ghi chú).
  5. Hệ thống thông báo nhập kho thành công và hiển thị số tồn mới cùng lịch sử nhập hàng.
- **Luồng ngoại lệ:**
  - **E1 (Không đủ quyền):** Tài khoản `STAFF` gửi request nhập kho trực tiếp → Server trả về `403 Forbidden`.
  - **E2 (Số lượng ≤ 0):** Hệ thống từ chối và giữ nguyên tồn kho.

---

## 8. Tiêu chí nghiệm thu
1. Chạy được ổn định trên Java 21 + MySQL theo đúng hướng dẫn trong `README.md`.
2. Có sẵn dữ liệu mẫu gồm ít nhất 2 tài khoản (`manager` / `staff`) và 8–12 sản phẩm đồ dùng thú cưng đa dạng (thức ăn chó/mèo, đồ chơi, phụ kiện) kèm tồn kho ban đầu.
3. Thực hiện thành công luồng bán hàng, lưu đơn hàng vào MySQL, khởi động lại ứng dụng vẫn tra cứu được đơn hàng và tồn kho sau bán.
4. Thử bán vượt quá tồn kho → hệ thống từ chối rõ ràng và tồn kho không bị thay đổi.
5. Kiểm thử tự động pass cho các quy tắc nghiệp vụ cốt lõi (tính tiền, validate số lượng, thiếu tồn kho, trừ kho, phân quyền).

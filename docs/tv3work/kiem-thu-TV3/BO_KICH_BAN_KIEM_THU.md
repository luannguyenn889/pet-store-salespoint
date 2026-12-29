# Kịch bản kiểm thử TV3
[Tổng quan và cách chạy](README.md) · [Bảng tra 31 lượt](testcase.xlsx)

## TV3-01 – Khởi tạo lại tài khoản mẫu

| Nội dung | Chi tiết |
|---|---|
| Yêu cầu | FR-01 |
| Điều kiện | Tài khoản staff đã tồn tại. |
| Thao tác | Ghi nhận ID, chạy lại trình khởi tạo và đọc tài khoản. |
| Mong đợi | Không thay tài khoản hoặc lưu mật khẩu rõ. |
| Thực tế | ID giữ nguyên. Chuỗi mật khẩu không chứa mật khẩu mẫu. |
| Đạt | H2 LT-01 · MySQL LT-45 |

[Phương thức demoAccountsAreNotOverwrittenAndPasswordsAreHashed](../../../petshopsalepoint/src/test/java/org/example/account/AccountSecurityTest.java#L164)

[LT-01](minh-chung/AccountSecurityTest.txt) · [LT-45](minh-chung/AccountSecurityMySqlIT.txt) · [MC-09-mysql-tai-khoan-va-vai-tro.png](minh-chung/MC-09-mysql-tai-khoan-va-vai-tro.png)

## TV3-02 – Đăng nhập sai mật khẩu

| Nội dung | Chi tiết |
|---|---|
| Yêu cầu | FR-01 |
| Điều kiện | Tài khoản manager đang hoạt động. |
| Thao tác | Gửi mật khẩu sai rồi mở trang báo lỗi. |
| Mong đợi | Không xác thực và hiện thông báo lỗi. |
| Thực tế | Chuyển đến /login?error và hiện “Không thể đăng nhập”. |
| Đạt | H2 LT-02 · MySQL LT-46 |

[Phương thức badPasswordDoesNotStartAuthenticatedSession](../../../petshopsalepoint/src/test/java/org/example/account/AccountSecurityTest.java#L80)

[LT-02](minh-chung/AccountSecurityTest.txt) · [LT-46](minh-chung/AccountSecurityMySqlIT.txt) · [MC-04-dang-nhap-that-bai.png](minh-chung/MC-04-dang-nhap-that-bai.png)

## TV3-03 – Thiếu thông tin đăng nhập

| Nội dung | Chi tiết |
|---|---|
| Yêu cầu | FR-01 |
| Điều kiện | Chưa đăng nhập, có mã CSRF hợp lệ. |
| Thao tác | Gửi lần lượt biểu mẫu trống, tên chỉ có dấu cách và mật khẩu trống. |
| Mong đợi | Báo đúng trường thiếu, không xác thực. |
| Thực tế | Ba phản hồi phân biệt both, username và password. Trang thiếu cả hai hiện đủ hai lỗi. |
| Đạt | H2 LT-03 · MySQL LT-47 |

[Phương thức missingLoginFieldsAreRejectedBeforeAuthentication](../../../petshopsalepoint/src/test/java/org/example/account/AccountSecurityTest.java#L60)

[LT-03](minh-chung/AccountSecurityTest.txt) · [LT-47](minh-chung/AccountSecurityMySqlIT.txt) · [MC-04a-bo-trong-hai-truong.png](minh-chung/MC-04a-bo-trong-hai-truong.png) · [MC-04b-bo-trong-mat-khau.png](minh-chung/MC-04b-bo-trong-mat-khau.png)

## TV3-04 – Từ chối tài khoản bị khóa

| Nội dung | Chi tiết |
|---|---|
| Yêu cầu | FR-01 |
| Điều kiện | Tài khoản staff2 đã bị vô hiệu hóa. |
| Thao tác | Đăng nhập bằng đúng thông tin của staff2. |
| Mong đợi | Không cho phép truy cập. |
| Thực tế | Không xác thực và chuyển đến /login?error. |
| Đạt | H2 LT-04 · MySQL LT-48 |

[Phương thức disabledAccountCannotLogin](../../../petshopsalepoint/src/test/java/org/example/account/AccountSecurityTest.java#L93)

[LT-04](minh-chung/AccountSecurityTest.txt) · [LT-48](minh-chung/AccountSecurityMySqlIT.txt)

## TV3-05 – Quyền của quản lý

| Nội dung | Chi tiết |
|---|---|
| Yêu cầu | FR-02 |
| Điều kiện | Đăng nhập manager. |
| Thao tác | Mở nhập kho, tạo sản phẩm, đơn hàng và giỏ. Gửi yêu cầu thanh toán có CSRF. |
| Mong đợi | Quản lý được nhập hàng và xem đơn, không được bán. |
| Thực tế | Ba trang quản lý trả 200. Giỏ và thanh toán trả 403. Trang chủ ẩn liên kết giỏ. |
| Đạt | H2 LT-05 · MySQL LT-49 |

[Phương thức managerCanRestockButCannotSell](../../../petshopsalepoint/src/test/java/org/example/account/AccountSecurityTest.java#L107)

[LT-05](minh-chung/AccountSecurityTest.txt) · [LT-49](minh-chung/AccountSecurityMySqlIT.txt) · [MC-02-dang-nhap-quan-ly.png](minh-chung/MC-02-dang-nhap-quan-ly.png) · [MC-08-tu-choi-gio-hang-403.png](minh-chung/MC-08-tu-choi-gio-hang-403.png)

## TV3-06 – Khách truy cập trang nội bộ

| Nội dung | Chi tiết |
|---|---|
| Yêu cầu | FR-01 |
| Điều kiện | Trình duyệt chưa có phiên xác thực. |
| Thao tác | Mở /login rồi truy cập /, /inventory, /orders và /cart. |
| Mong đợi | Trang đăng nhập mở được. Các trang nội bộ yêu cầu đăng nhập. |
| Thực tế | Trang đăng nhập trả 200 và có CSRF. Bốn đường dẫn chuyển về /login. |
| Đạt | H2 LT-06 · MySQL LT-50 |

[Phương thức guestMustLogin](../../../petshopsalepoint/src/test/java/org/example/account/AccountSecurityTest.java#L47)

[LT-06](minh-chung/AccountSecurityTest.txt) · [LT-50](minh-chung/AccountSecurityMySqlIT.txt) · [MC-01-giao-dien-dang-nhap.png](minh-chung/MC-01-giao-dien-dang-nhap.png)

## TV3-07 – Quyền của nhân viên

| Nội dung | Chi tiết |
|---|---|
| Yêu cầu | FR-02 |
| Điều kiện | Đăng nhập staff, gửi biểu mẫu có CSRF hợp lệ. |
| Thao tác | Xem sản phẩm, kho, giỏ, đơn. Thử thêm, sửa, ngừng bán và nhập kho. |
| Mong đợi | Cho phép xem và lập giỏ, chặn thao tác quản lý. |
| Thực tế | Bốn trang xem trả 200. Các yêu cầu quản lý trả 403 kể cả khi có CSRF. |
| Đạt | H2 LT-07 · MySQL LT-51 |

[Phương thức staffCanSellButCannotManageEvenWithValidCsrf](../../../petshopsalepoint/src/test/java/org/example/account/AccountSecurityTest.java#L126)

[LT-07](minh-chung/AccountSecurityTest.txt) · [LT-51](minh-chung/AccountSecurityMySqlIT.txt) · [MC-03-dang-nhap-nhan-vien.png](minh-chung/MC-03-dang-nhap-nhan-vien.png) · [MC-07-tu-choi-nhap-kho-403.png](minh-chung/MC-07-tu-choi-nhap-kho-403.png)

## TV3-08 – Đăng xuất và hủy phiên

| Nội dung | Chi tiết |
|---|---|
| Yêu cầu | FR-01 |
| Điều kiện | staff2 đã đăng nhập. |
| Thao tác | Gửi POST /logout thiếu CSRF rồi gửi lại có CSRF. Truy cập trang chủ. |
| Mong đợi | Từ chối yêu cầu thiếu mã và hủy phiên khi đăng xuất hợp lệ. |
| Thực tế | Lần đầu trả 403. Lần sau chuyển tới /login?logout, phiên cũ mất hiệu lực. |
| Đạt | H2 LT-08 · MySQL LT-52 |

[Phương thức logoutInvalidatesSessionAndRequiresCsrf](../../../petshopsalepoint/src/test/java/org/example/account/AccountSecurityTest.java#L148)

[LT-08](minh-chung/AccountSecurityTest.txt) · [LT-52](minh-chung/AccountSecurityMySqlIT.txt) · [MC-05-dang-xuat-thanh-cong.png](minh-chung/MC-05-dang-xuat-thanh-cong.png)

## TV3-09 – Tài khoản và mật khẩu trên MySQL

| Nội dung | Chi tiết |
|---|---|
| Yêu cầu | FR-01, FR-02 |
| Điều kiện | Cơ sở dữ liệu thử riêng có ba tài khoản mẫu. |
| Thao tác | Đọc tài khoản và vai trò, kiểm tra chuỗi băm và đối chiếu mật khẩu bằng bộ mã hóa. |
| Mong đợi | Đủ ba tài khoản hoạt động, đúng vai trò và mật khẩu BCrypt hợp lệ. |
| Thực tế | manager có vai trò MANAGER. staff và staff2 có vai trò STAFF. Cả ba chuỗi băm đều khớp. |
| Đạt | MySQL LT-53 |

[Phương thức verifyMySqlAccountsAndPasswordEncoding](../../../petshopsalepoint/src/test/java/org/example/account/AccountSecurityMySqlIT.java#L72)

[LT-53](minh-chung/AccountSecurityMySqlIT.txt) · [MC-09-mysql-tai-khoan-va-vai-tro.png](minh-chung/MC-09-mysql-tai-khoan-va-vai-tro.png)

## TV3-10 – Mở lại hóa đơn

| Nội dung | Chi tiết |
|---|---|
| Yêu cầu | FR-12, EX-07 |
| Điều kiện | staff bán hai bóng cao su, mỗi quả 30.000 đồng, trả tiền mặt. |
| Thao tác | Ghi tồn sau bán. Mở hai lần cùng trang chi tiết và đọc lại tồn, tổng đơn. |
| Mong đợi | Hiển thị đúng hóa đơn và nút in, giữ nguyên tồn và tổng tiền. |
| Thực tế | Cả hai lượt trả 200, có window.print() và 60.000 đồng. Tồn không đổi khi mở lại. |
| Đạt | H2 LT-39 · MySQL LT-54 |

[Phương thức reopeningInvoicePreservesStockAndOriginalTotal](../../../petshopsalepoint/src/test/java/org/example/order/OrderFlowAndHistoryTest.java#L113)

[LT-39](minh-chung/OrderFlowAndHistoryTest.txt) · [LT-54](minh-chung/OrderFlowAndHistoryMySqlIT.txt) · [sau-screen.png](minh-chung/sau-screen.png) · [sau.pdf](minh-chung/sau.pdf)

## TV3-11 – Đơn không tồn tại hoặc chưa hoàn tất

| Nội dung | Chi tiết |
|---|---|
| Yêu cầu | FR-12 |
| Điều kiện | Quản lý có mã giả. staff có đơn OPEN một sản phẩm. |
| Thao tác | Mở mã does-not-exist rồi mở đơn OPEN bằng tài khoản tạo đơn. |
| Mong đợi | Không hiển thị chi tiết hai đơn. |
| Thực tế | Cả hai yêu cầu trả HTTP 404. |
| Đạt | H2 LT-40 · MySQL LT-55 |

[Phương thức unknownAndOpenOrdersReturn404](../../../petshopsalepoint/src/test/java/org/example/order/OrderFlowAndHistoryTest.java#L211)

[LT-40](minh-chung/OrderFlowAndHistoryTest.txt) · [LT-55](minh-chung/OrderFlowAndHistoryMySqlIT.txt) · [MC-20-khong-ton-tai.png](minh-chung/MC-20-khong-ton-tai.png)

## TV3-12 – Giữ giá và phương thức thanh toán

| Nội dung | Chi tiết |
|---|---|
| Yêu cầu | FR-10, FR-12 |
| Điều kiện | staff mua ba gói thức ăn, giá 50.000 đồng mỗi gói. |
| Thao tác | Chốt chuyển khoản, đổi giá thành 99.000 đồng rồi xem lại đơn. |
| Mong đợi | Đơn hoàn tất và giữ giá tại thời điểm bán. |
| Thực tế | Đơn COMPLETED ghi chuyển khoản, người bán staff, đơn giá 50.000 đồng và tổng 150.000 đồng. |
| Đạt | H2 LT-41 · MySQL LT-56 |

[Phương thức staffSavesCompletedOrderWithSnapshotUnitPrice](../../../petshopsalepoint/src/test/java/org/example/order/OrderFlowAndHistoryTest.java#L76)

[LT-41](minh-chung/OrderFlowAndHistoryTest.txt) · [LT-56](minh-chung/OrderFlowAndHistoryMySqlIT.txt) · [MC-14-luu-don.txt](minh-chung/MC-14-luu-don.txt) · [MC-21-gia-cu.png](minh-chung/MC-21-gia-cu.png)

## TV3-13 – Quản lý không được lập đơn

| Nội dung | Chi tiết |
|---|---|
| Yêu cầu | FR-02, FR-10 |
| Điều kiện | Vai trò MANAGER, một sản phẩm và tiền mặt. |
| Thao tác | Gọi trực tiếp dịch vụ tạo và hoàn tất đơn. |
| Mong đợi | Chặn tạo đơn ở tầng dịch vụ. |
| Thực tế | Dịch vụ phát sinh AccessDeniedException. |
| Đạt | H2 LT-42 · MySQL LT-57 |

[Phương thức managerCannotCreateOrder](../../../petshopsalepoint/src/test/java/org/example/order/OrderFlowAndHistoryTest.java#L137)

[LT-42](minh-chung/OrderFlowAndHistoryTest.txt) · [LT-57](minh-chung/OrderFlowAndHistoryMySqlIT.txt)

## TV3-14 – Giới hạn xem và in đơn

| Nội dung | Chi tiết |
|---|---|
| Yêu cầu | FR-12, EX-07 |
| Điều kiện | staff và staff2 mỗi người có một đơn hoàn tất. |
| Thao tác | Mở danh sách bằng manager và staff. Mở đơn của staff2 bằng từng tài khoản trên. |
| Mong đợi | Quản lý xem cả hai đơn. Nhân viên chỉ xem và in đơn của mình. |
| Thực tế | Quản lý xem được và có nút in. staff chỉ thấy đơn mình, mở đơn khác nhận 403 và không có nút in. |
| Đạt | H2 LT-43 · MySQL LT-58 |

[Phương thức managerSeesAllOrdersWhileStaffSeesOnlyOwnOrders](../../../petshopsalepoint/src/test/java/org/example/order/OrderFlowAndHistoryTest.java#L162)

[LT-43](minh-chung/OrderFlowAndHistoryTest.txt) · [LT-58](minh-chung/OrderFlowAndHistoryMySqlIT.txt) · [MC-16-manager.png](minh-chung/MC-16-manager.png) · [MC-17-staff.png](minh-chung/MC-17-staff.png) · [MC-19-tu-choi.png](minh-chung/MC-19-tu-choi.png)

## TV3-15 – Từ chối giỏ trống

| Nội dung | Chi tiết |
|---|---|
| Yêu cầu | FR-10 |
| Điều kiện | staff có giỏ không chứa sản phẩm. |
| Thao tác | Gọi dịch vụ tạo đơn với giỏ trống và tiền mặt. |
| Mong đợi | Từ chối dữ liệu không hợp lệ. |
| Thực tế | Dịch vụ phát sinh IllegalArgumentException. |
| Đạt | H2 LT-44 · MySQL LT-59 |

[Phương thức emptyCartIsRejected](../../../petshopsalepoint/src/test/java/org/example/order/OrderFlowAndHistoryTest.java#L150)

[LT-44](minh-chung/OrderFlowAndHistoryTest.txt) · [LT-59](minh-chung/OrderFlowAndHistoryMySqlIT.txt)

## TV3-16 – Đối chiếu giá lịch sử bằng SQL

| Nội dung | Chi tiết |
|---|---|
| Yêu cầu | FR-10, FR-12 |
| Điều kiện | MySQL có 10 gói thức ăn giá 80.000 đồng. |
| Thao tác | Bán hai gói bằng chuyển khoản, đổi giá lên 120.000 đồng. Đọc bảng orders, order_line và tồn. |
| Mong đợi | Một đơn hoàn tất, thành tiền dòng giữ giá cũ, tồn giảm hai. |
| Thực tế | Một đơn COMPLETED, tên hàng giữ nguyên, thành tiền 160.000 đồng và tồn còn 8. |
| Đạt | MySQL LT-60 |

[Phương thức verifyMySqlOrderPersistenceAndSnapshot](../../../petshopsalepoint/src/test/java/org/example/order/OrderFlowAndHistoryMySqlIT.java#L85)

[LT-60](minh-chung/OrderFlowAndHistoryMySqlIT.txt) · [MC-15-truy-van-mysql.txt](minh-chung/MC-15-truy-van-mysql.txt)

## TV3-17 – Không trừ tồn khi đơn thất bại

| Nội dung | Chi tiết |
|---|---|
| Yêu cầu | FR-10, FR-11 |
| Điều kiện | MySQL có 2 đồ chơi, đơn giá 40.000 đồng. |
| Thao tác | staff yêu cầu mua 5 bằng tiền mặt. Đọc lại tồn sau khi bị từ chối. |
| Mong đợi | Không thể hoàn tất đơn vượt tồn. |
| Thực tế | Phát sinh OrderCompletionFailure. Tồn vẫn là 2. |
| Đạt | MySQL LT-61 |

[Phương thức failedOrderDoesNotReduceInventory](../../../petshopsalepoint/src/test/java/org/example/order/OrderFlowAndHistoryMySqlIT.java#L140)

[LT-61](minh-chung/OrderFlowAndHistoryMySqlIT.txt)

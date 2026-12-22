# Minh chứng đăng nhập, đăng xuất và phân quyền

**Phạm vi** · FR-01 và FR-02 của hệ thống Pet Shop Salespoint

Bộ minh chứng gồm 10 ảnh gốc, bảng so sánh quyền và liên kết mã nguồn. Có thể dùng các ảnh giao diện ở mục 6.3 của báo cáo, kết quả kiểm thử ở mục 6.4 và lịch sử Git ở phụ lục D. Mã MC dùng để nhóm tra cứu. MC-06 sử dụng hai ảnh MC-02 và MC-03.

> Trước khi công khai, kiểm tra tên đăng nhập tự điền ở MC-01, MC-04, MC-05, thanh dấu trang ở MC-07, MC-08 và phần giá trị băm ở MC-09. Nên dùng bản đã che thông tin riêng hoặc chụp lại bằng tài khoản mẫu.

## 1. FR-01 — Đăng nhập và đăng xuất

### MC-01 · Giao diện đăng nhập

Người dùng nhập tên đăng nhập và mật khẩu để bắt đầu phiên làm việc. Biểu mẫu che ký tự mật khẩu và giới thiệu hai vai trò quản lý, nhân viên.

![Biểu mẫu đăng nhập](minh-chung/FR01-FR02/MC-01-giao-dien-dang-nhap.png)

### MC-02 · Đăng nhập bằng tài khoản quản lý

Trang tổng quan hiển thị lời chào dành cho `manager` và nhãn `ROLE_MANAGER`. Menu quản lý có hai mục Thêm sản phẩm và Nhập hàng.

![Trang tổng quan của quản lý](minh-chung/FR01-FR02/MC-02-dang-nhap-quan-ly.png)

### MC-03 · Đăng nhập bằng tài khoản nhân viên

Trang tổng quan hiển thị tài khoản `staff` và nhãn `ROLE_STAFF`. Nhân viên thấy nút Mở giỏ hàng và mục Bán hàng & Giỏ. Menu không hiển thị thao tác thêm sản phẩm hoặc nhập kho.

![Trang tổng quan của nhân viên](minh-chung/FR01-FR02/MC-03-dang-nhap-nhan-vien.png)

### MC-04 · Đăng nhập thất bại

Hệ thống giữ người dùng ở trang đăng nhập và hiển thị thông báo “Không thể đăng nhập. Vui lòng kiểm tra thông tin tài khoản.” Ảnh không cho biết trường nào sai. Ca kiểm thử sai mật khẩu được ghi trong bộ kiểm thử ở MC-10.

![Thông báo khi đăng nhập thất bại](minh-chung/FR01-FR02/MC-04-dang-nhap-that-bai.png)

### MC-05 · Đăng xuất thành công

Sau khi đăng xuất, hệ thống trở về biểu mẫu và hiển thị thông báo thành công. Việc hủy phiên được kiểm tra riêng trong ca `logoutInvalidatesSessionAndRequiresCsrf`.

![Thông báo sau khi đăng xuất](minh-chung/FR01-FR02/MC-05-dang-xuat-thanh-cong.png)

## 2. FR-02 — Phân quyền theo vai trò

### MC-06 · So sánh giao diện của hai vai trò

| Nội dung trên trang tổng quan | [Quản lý · MC-02](minh-chung/FR01-FR02/MC-02-dang-nhap-quan-ly.png) | [Nhân viên · MC-03](minh-chung/FR01-FR02/MC-03-dang-nhap-nhan-vien.png) |
|---|---|---|
| Xem sản phẩm và tồn kho | Có | Có |
| Thêm sản phẩm, nhập hàng | Có | Không |
| Mở giỏ hàng | Không | Có |
| Phạm vi tra cứu ghi trên giao diện | Tất cả đơn | Đơn của tôi |

Hai ảnh thể hiện cách giao diện phân biệt vai trò. Các phân hệ còn ghi “Chờ tích hợp”. Cần kiểm tra quyền xem đơn bằng hai tài khoản nhân viên khi có đơn thực tế.

### MC-07 · Từ chối truy cập trang nhập kho

Trong kịch bản kiểm tra quyền nhân viên, người dùng mở trực tiếp `/inventory/restock`. Ảnh cho thấy đúng đường dẫn và thông báo HTTP 403 Forbidden. Đối chiếu với ca `staffCanSellButCannotManageEvenWithValidCsrf` để xác định vai trò được kiểm thử.

![Trang nhập kho hiển thị lỗi 403](minh-chung/FR01-FR02/MC-07-tu-choi-nhap-kho-403.png)

### MC-08 · Từ chối truy cập giỏ hàng

Trong kịch bản kiểm tra quyền quản lý, người dùng mở trực tiếp `/cart`. Ảnh hiển thị thông báo HTTP 403 Forbidden và nút Về trang chủ. Đối chiếu với ca `managerCanRestockButCannotSell`. Cả hai ảnh lỗi đều không hiển thị tài khoản đang đăng nhập.

![Trang giỏ hàng hiển thị lỗi 403](minh-chung/FR01-FR02/MC-08-tu-choi-gio-hang-403.png)

## 3. Dữ liệu và kết quả kiểm thử

### MC-09 · Tài khoản và vai trò trong MySQL

Truy vấn nối bảng `user_account` và `user_account_roles` trong cơ sở dữ liệu `petshop_salespoint`. Cả ba tài khoản đều có `enabled = 1`. Tài khoản `manager` có vai trò MANAGER, còn `staff` và `staff2` có vai trò STAFF. Giá trị hiển thị có tiền tố phù hợp với BCrypt. Ảnh này chứng minh dữ liệu được lưu trong MySQL, chưa xác nhận các phiên trên giao diện dùng chính cơ sở dữ liệu đó.

![Kết quả truy vấn tài khoản và vai trò trong MySQL](minh-chung/FR01-FR02/MC-09-mysql-tai-khoan-va-vai-tro.png)

### MC-10 · Kết quả kiểm thử tự động

Maven báo BUILD SUCCESS cho [AccountSecurityTest](../../petshopsalepoint/src/test/java/org/example/account/AccountSecurityTest.java). Nhật ký hiển thị kết nối `jdbc:h2:mem:petshop_demo`, do đó kết quả dưới đây áp dụng cho H2.

| Tổng số ca | Đạt | Thất bại | Lỗi | Bỏ qua |
|---:|---:|---:|---:|---:|
| 7 | 7 | 0 | 0 | 0 |

![Kết quả Maven chạy bảy ca kiểm thử trên H2](minh-chung/FR01-FR02/MC-10-ket-qua-kiem-thu-h2.png)

### MC-11 · Mã nguồn và commit triển khai FR-01, FR-02

Ngày 22/12/2026, tài khoản `luannguyenn889` ghi nhận thay đổi tại commit `de4f41b` với nội dung “feat(auth): hoàn thiện giao diện, phân quyền FR-01/FR-02 và kiểm thử”. Ảnh chụp lịch sử GitHub trên nhánh `feature/dev`.

![Commit de4f41b trên nhánh feature/dev](minh-chung/FR01-FR02/MC-11-commit-fr01-fr02-de4f41b.png)

#### Mã nguồn đối chiếu

| Tệp | Nội dung có thể kiểm tra |
|---|---|
| [SecurityConfig.java](../../petshopsalepoint/src/main/java/org/example/config/SecurityConfig.java) | Quyền theo đường dẫn, xử lý đăng nhập, đăng xuất và hủy phiên |
| [DemoAccounts.java](../../petshopsalepoint/src/main/java/org/example/config/DemoAccounts.java) | Tạo tài khoản và gán vai trò qua Salespoint |
| [CurrentUserService.java](../../petshopsalepoint/src/main/java/org/example/account/CurrentUserService.java) | Lấy tài khoản hiện tại qua AuthenticationManagement |
| [AccountController.java](../../petshopsalepoint/src/main/java/org/example/account/AccountController.java) | Hiển thị trang đăng nhập, trang chủ và các trang kiểm tra quyền |

### MC-12 · Lịch sử đóng góp cá nhân

Phụ lục D có thể dùng lại [ảnh commit ở MC-11](minh-chung/FR01-FR02/MC-11-commit-fr01-fr02-de4f41b.png). Đã đối chiếu commit `de4f41b` trên hai nhánh `feature/dev` và `feature/login-authorization`. Dùng `git show --stat de4f41b` để xem danh sách tệp đã thay đổi.

## 4. Kết luận

Ảnh hiện có đủ minh họa các màn hình chính, hai vai trò và hai tình huống từ chối truy cập. Để xác nhận hoạt động với MySQL, cần lưu kết quả chạy đăng nhập và kiểm tra quyền trên ứng dụng kết nối MySQL. Khi các chức năng nghiệp vụ được tích hợp, kiểm tra lại thao tác ghi trái quyền và quyền xem đơn của từng nhân viên.

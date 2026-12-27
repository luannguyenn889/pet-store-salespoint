# Minh chứng TV2 · Giỏ hàng, thanh toán và tồn kho

**FR-07 · FR-08 · FR-09 · FR-11 | 23/12/2026 | feature/checkout | giỏ hàng [d70cbb0](https://github.com/luannguyenn889/pet-store-salespoint/commit/d70cbb0ac805ee74b5404db3106bdf46cb06c723), checkout [a691b70](https://github.com/luannguyenn889/pet-store-salespoint/commit/a691b70021da7db091bb70b90d8ea15dc49faeb4) và giao diện thanh toán [da1e457](https://github.com/luannguyenn889/pet-store-salespoint/commit/da1e457ab23e81a5b59903305a6ffc08a453fa75)**

Ảnh giao diện chụp trong Edge từ ứng dụng Spring Boot đang chạy trên localhost, dùng schema petshop_salespoint của XAMPP (MariaDB 10.11.16). Profile demo nạp danh mục và tài khoản của nhóm. Quản lý nhập thêm 10 gói CAT-01 từ màn hình kho. Nhân viên lập giỏ, thanh toán và kiểm tra hóa đơn trên bản ghép đủ ba thành viên. Ảnh SQL được chụp trực tiếp trong phpMyAdmin. Ảnh commit được chụp trên GitHub.

**Đơn kiểm chứng** `8b6e78d2-5e20-4259-93f2-4591f1f9d5ac` · nhân viên staff · Tiền mặt · CAT-01 × 3 · 150.000 đồng · COMPLETED.

## Tổng hợp kết quả

| Nội dung | Kết quả đã đối chiếu | Minh chứng |
|---|---|---|
| Giỏ hàng và tính tiền | Hai dòng hàng có tổng 160.000 đồng. Xóa dòng thứ hai còn 100.000 đồng. Số lượng sai bị từ chối. | [Giỏ hai dòng](FR07-FR08/MC-03-hai-dong-160k.png) · [Sau khi xóa](FR07-FR08/MC-04-xoa-dong-con-100k.png) · [9 ca IntelliJ](KIEM-THU-GIT/MC-27-intellij-cart-9-ca.png) |
| Thanh toán và trừ tồn | Đơn 8B6E78D2 ghi 3 gói CAT-01, tổng 150.000 đồng. Tồn từ 12 xuống 9. | [Hóa đơn](FR09-FR11/MC-17-chi-tiet-hoa-don.png) · [Đối chiếu đơn và tồn](KIEM-THU-GIT/MC-25-mysql-don-dong-hang-va-ton.png) |
| Từ chối và hoàn tác | Khi còn 9, thử bán 10 bị từ chối, tồn và số đơn giữ nguyên. Ca mô phỏng lỗi sau hoàn tất xác nhận rollback cả đơn và tồn, giỏ vẫn giữ 3 gói. | [Thông báo vượt tồn](FR09-FR11/MC-19-tu-choi-ban-vuot-ton.png) · [11 ca Checkout trên IntelliJ](KIEM-THU-GIT/MC-26-intellij-checkout-11-ca.png) |

Kiểm thử Maven trên bản tích hợp đạt **45/45** sau merge cart và **55/55** sau merge checkout. Mỗi lượt gồm 15 ca trên MySQL 8.0.45 riêng. Ảnh giao diện và phpMyAdmin dùng cơ sở dữ liệu demo XAMPP mô tả ở trên. [Bản tích hợp ngày 23/12/2026](https://github.com/luannguyenn889/pet-store-salespoint/commit/25cad0208a814ce02a00071239ceedeff03852f2)

Lượt Maven tích hợp ngày 27/12/2026 đạt **61/61 lượt** (44 H2 và 17 MySQL 8.0.45), gồm **20/20 ca của TV2** (9 giỏ hàng và 11 checkout, đều trên H2). Ảnh MC-26 ghi nhận 11/11 ca checkout trên IntelliJ ngày 27/12/2026. [Bảng kết quả và ca mới](../PHU_LUC_C_KIEM_THU.md#kiểm-thử-tự-động)

## FR-07 và FR-08 · Giỏ hàng và tính tiền trên máy chủ

| Mã | Thao tác đã chạy | Kết quả |
|---|---|---|
| MC-01 | Mở /cart trước khi lập giỏ | Hiện nút tạo giỏ mới. [Ảnh](FR07-FR08/MC-01-chua-mo-gio.png) |
| MC-02 | Bấm Tạo giỏ hàng mới | Đang mở giỏ, chưa có sản phẩm. [Ảnh](FR07-FR08/MC-02-mo-gio.png) |
| MC-03 | Thêm 2 CAT-01 giá 50.000 đồng và 3 DOG-02 giá 20.000 đồng | Hai thành tiền 100.000 và 60.000 đồng, tổng 160.000 đồng. [Ảnh](FR07-FR08/MC-03-hai-dong-160k.png) |
| MC-04 | Xóa riêng dòng DOG-02 | Còn 2 CAT-01 và 100.000 đồng. [Ảnh](FR07-FR08/MC-04-xoa-dong-con-100k.png) |
| MC-05–07 | Lần lượt nhập 0, −2 và 1,5 (gửi dạng 1.5) | Cả ba lần báo lỗi số nguyên dương và giữ tổng 100.000 đồng. [0](FR07-FR08/MC-05-so-0.png) · [Âm](FR07-FR08/MC-06-so-am.png) · [Lẻ](FR07-FR08/MC-07-so-le.png) |
| MC-08–10 | Gửi thao tác thêm từ biểu mẫu của ba sản phẩm có nút Chặn bán | Máy chủ cũng chặn [hết hạn](FR07-FR08/MC-08-chan-hang-het-han.png), [ngừng bán](FR07-FR08/MC-09-chan-hang-ngung-ban.png) và [hết hàng](FR07-FR08/MC-10-chan-het-hang.png). |
| MC-11 | Bấm Làm trống | Giỏ vẫn mở, các dòng đã được xóa. [Ảnh](FR07-FR08/MC-11-lam-trong-gio.png) |
| MC-12 và MC-15 | Nhập 4 gói rồi sửa còn 3 | Tổng giảm từ [200.000 đồng](FR07-FR08/MC-12-bon-goi-200k.png) xuống [150.000 đồng](FR09-FR11/MC-15-ba-goi-150k-chon-thanh-toan.png). |

## FR-09 và FR-11 · Bán hàng và kiểm tra tồn

| Mã | Thao tác đã chạy | Kết quả |
|---|---|---|
| MC-13–14 | Quản lý xem tồn rồi nhập thêm 10 | CAT-01 từ [2](FR09-FR11/MC-13-ton-kho-ban-dau.png) lên [12](FR09-FR11/MC-14-ton-kho-truoc-ban.png). |
| MC-15 | Chọn lần lượt các phương thức mô phỏng | Tùy chọn hiện tại có nền xanh. Ảnh ghi lúc chọn [Chuyển khoản](FR09-FR11/MC-15-ba-goi-150k-chon-thanh-toan.png). |
| MC-16–17 | Chọn lại Tiền mặt, xác nhận và mở đơn từ thẻ kết quả | [Thẻ thanh toán thành công](FR09-FR11/MC-16-thanh-toan-thanh-cong.png) và [chi tiết đơn](FR09-FR11/MC-17-chi-tiet-hoa-don.png) đều ghi 150.000 đồng. |
| MC-18–20 | Xem tồn, thử mua 10 rồi mở lại lịch sử | Kho [còn 9](FR09-FR11/MC-18-ton-kho-sau-ban.png), lần mua 10 [bị từ chối](FR09-FR11/MC-19-tu-choi-ban-vuot-ton.png) và [lịch sử chỉ có một đơn](FR09-FR11/MC-20-lich-su-sau-giao-dich-loi.png). |
| MC-21–23 | Dùng cùng hóa đơn với manager và staff2 | [Quản lý mở được](FR09-FR11/MC-21-quan-ly-xem-don.png). [Danh sách staff2 không có đơn này](FR09-FR11/MC-22-nhan-vien-khac-khong-thay-don.png). [Truy cập trực tiếp bằng staff2 trả 403](FR09-FR11/MC-23-tu-choi-mo-don-cua-nguoi-khac.png). |
| MC-29 | Khởi động lại Spring Boot, đăng nhập lại và mở mã đơn từ cùng cơ sở dữ liệu petshop_salespoint | Hóa đơn 150.000 đồng vẫn mở được và tồn còn 9. [Ảnh](FR09-FR11/MC-29-hoa-don-sau-khoi-dong-lai.png) |

## MySQL, IntelliJ và lịch sử Git

| Mã | Nội dung | Minh chứng |
|---|---|---|
| MC-24 | phpMyAdmin đối chiếu CAT-01 đã nhập 12, bán 3, còn 9 và có một đơn hoàn tất. | [Ảnh truy vấn và kết quả](KIEM-THU-GIT/MC-24-doi-chieu-ton-va-so-don.png) |
| MC-25 | phpMyAdmin hiển thị đơn COMPLETED, dòng hàng 3 gói, thành tiền 150.000 đồng và tồn 9. | [Ảnh truy vấn và kết quả](KIEM-THU-GIT/MC-25-mysql-don-dong-hang-va-ton.png) |
| MC-26 | CheckoutControllerTest đạt 11/11 trên IntelliJ, gồm ca giữ phương thức thanh toán, bán vượt tồn, hoàn tác và bán đồng thời. | [Ảnh IntelliJ](KIEM-THU-GIT/MC-26-intellij-checkout-11-ca.png) |
| MC-27 | CartControllerTest đạt 9/9 trong IntelliJ, gồm sửa giỏ, tính tổng, lọc và phân quyền. | [Ảnh IntelliJ](KIEM-THU-GIT/MC-27-intellij-cart-9-ca.png) |
| MC-30–32 | Ảnh trực tiếp trên GitHub ghi lại lịch sử trước khi tách chỉnh sửa bố cục giỏ khỏi commit giao diện thanh toán. | [Commit checkout](KIEM-THU-GIT/MC-30-commit-checkout-tren-github.png) · [Lịch sử feature/cart](KIEM-THU-GIT/MC-31-lich-su-feature-cart-tren-github.png) · [Commit giao diện](KIEM-THU-GIT/MC-32-commit-giao-dien-tren-github.png) |
| MC-33 | Schema petshop_salespoint ở địa chỉ localhost được chỉ định. Trước khi nhập thêm 10 và bán, CAT-01 tồn 2 và chưa có đơn. | [Ảnh phpMyAdmin](KIEM-THU-GIT/MC-33-phpmyadmin-petshop-salespoint.png) |

Hai ảnh IntelliJ ghi lại 9 ca giỏ hàng và 11 ca checkout, chạy bằng JDK 22. [Mã kiểm thử checkout](https://github.com/luannguyenn889/pet-store-salespoint/blob/feature/checkout/petshopsalepoint/src/test/java/org/example/checkout/CheckoutControllerTest.java)

# Minh chứng TV2 · Giỏ hàng, thanh toán và tồn kho

**FR-07 · FR-08 · FR-09 · FR-11 | 23/12/2026 | feature/checkout | giỏ hàng [d70cbb0](https://github.com/luannguyenn889/pet-store-salespoint/commit/d70cbb0ac805ee74b5404db3106bdf46cb06c723), checkout [a691b70](https://github.com/luannguyenn889/pet-store-salespoint/commit/a691b70021da7db091bb70b90d8ea15dc49faeb4) và giao diện thanh toán [da1e457](https://github.com/luannguyenn889/pet-store-salespoint/commit/da1e457ab23e81a5b59903305a6ffc08a453fa75)**

Ảnh demo Tiền mặt và đối chiếu phpMyAdmin dùng schema `petshop_salespoint` trên XAMPP (MariaDB 10.11.16). Ảnh bổ sung lấy từ bản demo trên H2. Bộ [Bộ kịch bản kiểm thử](../BO_KICH_BAN_KIEM_THU.md) ghi 9 ca giỏ hàng và 11 ca checkout, đạt **20/20**.

**Đơn kiểm chứng** `8b6e78d2-5e20-4259-93f2-4591f1f9d5ac` · nhân viên staff · Tiền mặt · CAT-01 × 3 · 150.000 đồng · COMPLETED.

## Tổng hợp kết quả

| Nội dung | Kết quả đã đối chiếu | Minh chứng |
|---|---|---|
| Giỏ hàng và tính tiền | Hai dòng hàng có tổng 160.000 đồng. Xóa dòng thứ hai còn 100.000 đồng. Số lượng sai bị từ chối. | [Giỏ hai dòng](FR07-FR08/TC-CART-02-them-hai-mat-hang-va-tinh-tong.png) · [Sau khi xóa](FR07-FR08/TC-CART-03-xoa-mot-dong-trong-gio.png) |
| Thanh toán và trừ tồn | Đơn 8B6E78D2 ghi 3 gói CAT-01, tổng 150.000 đồng. Tồn từ 12 xuống 9. | [Hóa đơn](FR09-FR11/TC-CHECKOUT-01-ban-3-goi-bang-tien-mat-04-hoa-don.png) · [Đối chiếu đơn và tồn](KIEM-THU-GIT/MC-25-mysql-don-dong-hang-va-ton.png) |
| Từ chối và hoàn tác | Khi còn 9, thử bán 10 bị từ chối, tồn và số đơn giữ nguyên. Ca mô phỏng lỗi sau hoàn tất xác nhận rollback cả đơn và tồn, giỏ vẫn giữ 3 gói. | [Thông báo vượt tồn](FR09-FR11/TC-CHECKOUT-04-vuot-ton-sua-gio-roi-thanh-toan-lai-01-vuot-ton.png) · [Kết quả hoàn tác](FR09-FR11/TC-CHECKOUT-08-hoan-tac-khi-loi-sau-hoan-tat-don.png) |

## FR-07 và FR-08 · Giỏ hàng và tính tiền trên máy chủ

| Mã | Thao tác đã chạy | Kết quả |
|---|---|---|
| MC-01 | Mở /cart trước khi lập giỏ | Hiện nút tạo giỏ mới. [Ảnh](FR07-FR08/TC-CART-01-mo-man-hinh-va-tao-gio-moi-01-chua-mo-gio.png) |
| MC-02 | Bấm Tạo giỏ hàng mới | Đang mở giỏ, chưa có sản phẩm. [Ảnh](FR07-FR08/TC-CART-01-mo-man-hinh-va-tao-gio-moi-02-da-mo-gio.png) |
| MC-03 | Thêm 2 CAT-01 giá 50.000 đồng và 3 DOG-02 giá 20.000 đồng | Hai thành tiền 100.000 và 60.000 đồng, tổng 160.000 đồng. [Ảnh](FR07-FR08/TC-CART-02-them-hai-mat-hang-va-tinh-tong.png) |
| MC-04 | Xóa riêng dòng DOG-02 | Còn 2 CAT-01 và 100.000 đồng. [Ảnh](FR07-FR08/TC-CART-03-xoa-mot-dong-trong-gio.png) |
| MC-05–07 | Lần lượt nhập 0, −2 và 1,5 (gửi dạng 1.5) | Cả ba lần báo lỗi số nguyên dương và giữ tổng 100.000 đồng. [Nhập 0](FR07-FR08/TC-CART-04-tu-choi-so-luong-khong-hop-le-01-so-0.png) · [Nhập số âm](FR07-FR08/TC-CART-04-tu-choi-so-luong-khong-hop-le-02-so-am.png) · [Nhập số lẻ](FR07-FR08/TC-CART-04-tu-choi-so-luong-khong-hop-le-03-so-le.png) · [Thông báo và giỏ giữ nguyên](FR07-FR08/TC-CART-04-tu-choi-so-luong-khong-hop-le-04-thong-bao-va-gio-giu-nguyen.png) |
| MC-08–10 | Gửi thao tác thêm từ biểu mẫu của ba sản phẩm có nút Chặn bán | Máy chủ cũng chặn [hết hạn](FR07-FR08/TC-CART-05-chan-them-san-pham-het-han.png), [ngừng bán](FR07-FR08/TC-CART-06-chan-them-san-pham-ngung-ban.png) và [hết hàng](FR07-FR08/TC-CART-07-chan-them-san-pham-het-hang.png). |
| MC-11 | Bấm Làm trống | Giỏ vẫn mở, các dòng đã được xóa. [Ảnh](FR07-FR08/TC-CART-08-lam-trong-gio-hien-tai.png) |
| MC-12 và MC-15 | Nhập 4 gói rồi sửa còn 3 | Tổng giảm từ [200.000 đồng](FR07-FR08/TC-CART-09-sua-so-luong-tu-4-xuong-3-01-4-goi.png) xuống [150.000 đồng](FR09-FR11/TC-CART-09-sua-so-luong-tu-4-xuong-3-02-3-goi.png). |

## FR-09 và FR-11 · Bán hàng và kiểm tra tồn

| Mã | Thao tác đã chạy | Kết quả |
|---|---|---|
| MC-13–14 | Quản lý xem tồn rồi nhập thêm 10 | CAT-01 từ [2](FR09-FR11/TC-CHECKOUT-01-ban-3-goi-bang-tien-mat-01-ton-ban-dau.png) lên [12](FR09-FR11/TC-CHECKOUT-01-ban-3-goi-bang-tien-mat-02-ton-truoc-ban.png). |
| MC-15 | Chọn lần lượt các phương thức mô phỏng | Tùy chọn hiện tại có nền xanh. Ảnh ghi lúc chọn [Chuyển khoản](FR09-FR11/TC-CART-09-sua-so-luong-tu-4-xuong-3-02-3-goi.png). |
| MC-16–17 | Chọn lại Tiền mặt, xác nhận và mở đơn từ thẻ kết quả | [Thẻ thanh toán thành công](FR09-FR11/TC-CHECKOUT-01-ban-3-goi-bang-tien-mat-03-thanh-cong.png) và [chi tiết đơn](FR09-FR11/TC-CHECKOUT-01-ban-3-goi-bang-tien-mat-04-hoa-don.png) đều ghi 150.000 đồng. |
| MC-18–20 | Xem tồn, thử mua 10 rồi mở lại lịch sử | Kho [còn 9](FR09-FR11/TC-CHECKOUT-01-ban-3-goi-bang-tien-mat-05-ton-sau-ban.png), lần mua 10 [bị từ chối](FR09-FR11/TC-CHECKOUT-04-vuot-ton-sua-gio-roi-thanh-toan-lai-01-vuot-ton.png) và [lịch sử chỉ có một đơn](FR09-FR11/TC-CHECKOUT-04-vuot-ton-sua-gio-roi-thanh-toan-lai-02-lich-su.png). |
| MC-21–23 | Dùng cùng hóa đơn với manager và staff2 | [Quản lý mở được](FR09-FR11/MC-21-quan-ly-xem-don.png). [Danh sách staff2 không có đơn này](FR09-FR11/MC-22-nhan-vien-khac-khong-thay-don.png). [Truy cập trực tiếp bằng staff2 trả 403](FR09-FR11/MC-23-tu-choi-mo-don-cua-nguoi-khac.png). |
| MC-29 | Khởi động lại Spring Boot, đăng nhập lại và mở mã đơn từ cùng cơ sở dữ liệu petshop_salespoint | Hóa đơn 150.000 đồng vẫn mở được và tồn còn 9. [Ảnh](FR09-FR11/MC-29-hoa-don-sau-khoi-dong-lai.png) |

## Đối chiếu dữ liệu và lịch sử Git

| Mã | Nội dung | Minh chứng |
|---|---|---|
| MC-24 | phpMyAdmin đối chiếu CAT-01 đã nhập 12, bán 3, còn 9 và có một đơn hoàn tất. | [Ảnh truy vấn và kết quả](KIEM-THU-GIT/MC-24-doi-chieu-ton-va-so-don.png) |
| MC-25 | phpMyAdmin hiển thị đơn COMPLETED, dòng hàng 3 gói, thành tiền 150.000 đồng và tồn 9. | [Ảnh truy vấn và kết quả](KIEM-THU-GIT/MC-25-mysql-don-dong-hang-va-ton.png) |
| MC-30–32 | Ảnh trực tiếp trên GitHub ghi lại lịch sử trước khi tách chỉnh sửa bố cục giỏ khỏi commit giao diện thanh toán. | [Commit checkout](KIEM-THU-GIT/MC-30-commit-checkout-tren-github.png) · [Lịch sử feature/cart](KIEM-THU-GIT/MC-31-lich-su-feature-cart-tren-github.png) · [Commit giao diện](KIEM-THU-GIT/MC-32-commit-giao-dien-tren-github.png) |
| MC-33 | Schema petshop_salespoint ở địa chỉ localhost được chỉ định. Trước khi nhập thêm 10 và bán, CAT-01 tồn 2 và chưa có đơn. | [Ảnh phpMyAdmin](KIEM-THU-GIT/MC-33-phpmyadmin-petshop-salespoint.png) |

## Tra ảnh theo mã ca

Hai ca TC-CHECKOUT-08 và TC-CHECKOUT-11 chụp kết quả gọi trực tiếp dịch vụ trên môi trường H2. Các ảnh Checkout chụp lại dùng dữ liệu của bản demo độc lập.

| Mã ca | Ảnh minh chứng |
|---|---|
| TC-CART-01 | [Ảnh 1](FR07-FR08/TC-CART-01-mo-man-hinh-va-tao-gio-moi-01-chua-mo-gio.png) · [Ảnh 2](FR07-FR08/TC-CART-01-mo-man-hinh-va-tao-gio-moi-02-da-mo-gio.png) |
| TC-CART-02 | [Ảnh 1](FR07-FR08/TC-CART-02-them-hai-mat-hang-va-tinh-tong.png) |
| TC-CART-03 | [Ảnh 1](FR07-FR08/TC-CART-03-xoa-mot-dong-trong-gio.png) |
| TC-CART-04 | [Ảnh 1](FR07-FR08/TC-CART-04-tu-choi-so-luong-khong-hop-le-01-so-0.png) · [Ảnh 2](FR07-FR08/TC-CART-04-tu-choi-so-luong-khong-hop-le-02-so-am.png) · [Ảnh 3](FR07-FR08/TC-CART-04-tu-choi-so-luong-khong-hop-le-03-so-le.png) · [Ảnh kết quả](FR07-FR08/TC-CART-04-tu-choi-so-luong-khong-hop-le-04-thong-bao-va-gio-giu-nguyen.png) |
| TC-CART-05 | [Ảnh 1](FR07-FR08/TC-CART-05-chan-them-san-pham-het-han.png) |
| TC-CART-06 | [Ảnh 1](FR07-FR08/TC-CART-06-chan-them-san-pham-ngung-ban.png) |
| TC-CART-07 | [Ảnh 1](FR07-FR08/TC-CART-07-chan-them-san-pham-het-hang.png) |
| TC-CART-08 | [Ảnh 1](FR07-FR08/TC-CART-08-lam-trong-gio-hien-tai.png) |
| TC-CART-09 | [Ảnh 1](FR07-FR08/TC-CART-09-sua-so-luong-tu-4-xuong-3-01-4-goi.png) · [Ảnh 2](FR09-FR11/TC-CART-09-sua-so-luong-tu-4-xuong-3-02-3-goi.png) |
| TC-CHECKOUT-01 | [Ảnh 1](FR09-FR11/TC-CHECKOUT-01-ban-3-goi-bang-tien-mat-01-ton-ban-dau.png) · [Ảnh 2](FR09-FR11/TC-CHECKOUT-01-ban-3-goi-bang-tien-mat-02-ton-truoc-ban.png) · [Ảnh 3](FR09-FR11/TC-CHECKOUT-01-ban-3-goi-bang-tien-mat-03-thanh-cong.png) · [Ảnh 4](FR09-FR11/TC-CHECKOUT-01-ban-3-goi-bang-tien-mat-04-hoa-don.png) · [Ảnh 5](FR09-FR11/TC-CHECKOUT-01-ban-3-goi-bang-tien-mat-05-ton-sau-ban.png) |
| TC-CHECKOUT-02 | [Ảnh 1](FR09-FR11/TC-CHECKOUT-02-ban-3-goi-bang-chuyen-khoan.png) |
| TC-CHECKOUT-03 | [Ảnh 1](FR09-FR11/TC-CHECKOUT-03-ban-3-goi-bang-the.png) |
| TC-CHECKOUT-04 | [Ảnh 1](FR09-FR11/TC-CHECKOUT-04-vuot-ton-sua-gio-roi-thanh-toan-lai-01-vuot-ton.png) · [Ảnh 2](FR09-FR11/TC-CHECKOUT-04-vuot-ton-sua-gio-roi-thanh-toan-lai-02-lich-su.png) · [Ảnh 3](FR09-FR11/TC-CHECKOUT-04-vuot-ton-sua-gio-roi-thanh-toan-lai-03-thu-lai.png) |
| TC-CHECKOUT-05 | [Ảnh 1](FR09-FR11/TC-CHECKOUT-05-giu-the-khi-sua-gio-va-dat-lai-khi-tao-gio-moi-01-giu-the.png) · [Ảnh 2](FR09-FR11/TC-CHECKOUT-05-giu-the-khi-sua-gio-va-dat-lai-khi-tao-gio-moi-02-gio-moi.png) |
| TC-CHECKOUT-06 | [Ảnh 1](FR09-FR11/TC-CHECKOUT-06-tinh-theo-gia-moi-va-bo-qua-tong-tien-gui-kem.png) |
| TC-CHECKOUT-07 | [Ảnh 1](FR09-FR11/TC-CHECKOUT-07-tu-choi-san-pham-vua-ngung-ban.png) |
| TC-CHECKOUT-08 | [Ảnh 1](FR09-FR11/TC-CHECKOUT-08-hoan-tac-khi-loi-sau-hoan-tat-don.png) |
| TC-CHECKOUT-09 | [Ảnh 1](FR09-FR11/TC-CHECKOUT-09-hai-nhan-vien-cung-mua-goi-cuoi-01-phien-1.png) · [Ảnh 2](FR09-FR11/TC-CHECKOUT-09-hai-nhan-vien-cung-mua-goi-cuoi-02-phien-2.png) |
| TC-CHECKOUT-10 | [Ảnh 1](FR09-FR11/TC-CHECKOUT-10-tu-choi-phuong-thuc-rong-ma-la-va-vai-tro-quan-ly-01-ma-rong.png) · [Ảnh 2](FR09-FR11/TC-CHECKOUT-10-tu-choi-phuong-thuc-rong-ma-la-va-vai-tro-quan-ly-02-ma-la.png) · [Ảnh 3](FR09-FR11/TC-CHECKOUT-10-tu-choi-phuong-thuc-rong-ma-la-va-vai-tro-quan-ly-03-quan-ly.png) |
| TC-CHECKOUT-11 | [Ảnh 1](FR09-FR11/TC-CHECKOUT-11-tu-choi-hoan-tat-don-chua-thanh-toan.png) |

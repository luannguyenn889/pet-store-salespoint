# Phụ lục C · Kiểm thử và kết quả mục 6.4

## Kiểm thử theo kịch bản giỏ hàng và thanh toán

[Bộ kịch bản giỏ hàng và thanh toán](BO_KICH_BAN_KIEM_THU.md) ghi **20/20 ca đạt**. Mỗi ca có dữ liệu đầu vào, các bước thực hiện, kết quả mong đợi, kết quả thực tế và ảnh minh chứng theo mã ca. Các ca giỏ hàng và một số ca checkout dùng dữ liệu demo trên XAMPP (MariaDB). Những lần kiểm tra bổ sung dùng một bản demo H2 riêng.

| Nhóm | Mã ca | Kết quả | Minh chứng |
|---|---|---:|---|
| Giỏ hàng | TC-CART-01 đến TC-CART-09 | 9/9 | [TC-CART-02 · hai dòng, tổng 160.000 đồng](minh-chung/FR07-FR08/TC-CART-02-them-hai-mat-hang-va-tinh-tong.png) |
| Thanh toán | TC-CHECKOUT-01 đến TC-CHECKOUT-11 | 11/11 | [TC-CHECKOUT-01 · hóa đơn 150.000 đồng, tồn còn 9](minh-chung/FR09-FR11/TC-CHECKOUT-01-ban-3-goi-bang-tien-mat-03-thanh-cong.png) · [TC-CHECKOUT-04 · từ chối bán vượt tồn](minh-chung/FR09-FR11/TC-CHECKOUT-04-vuot-ton-sua-gio-roi-thanh-toan-lai-01-vuot-ton.png) |

[Xem toàn bộ 20 ca và ảnh theo mã](BO_KICH_BAN_KIEM_THU.md) · [Tải tệp Excel](testcase.xlsx)

### Ảnh minh chứng đại diện

![TC-CART-02. Giỏ có hai dòng, tổng 160.000 đồng.](minh-chung/FR07-FR08/TC-CART-02-them-hai-mat-hang-va-tinh-tong.png)

**Hình C.1.** TC-CART-02 hiển thị hai dòng hàng với tổng 160.000 đồng.

![TC-CHECKOUT-01. Hóa đơn Tiền mặt 150.000 đồng, tồn còn 9 gói.](minh-chung/FR09-FR11/TC-CHECKOUT-01-ban-3-goi-bang-tien-mat-03-thanh-cong.png)

**Hình C.2.** TC-CHECKOUT-01 ghi nhận bán 3 gói bằng Tiền mặt. Hóa đơn là 150.000 đồng và tồn giảm từ 12 xuống 9.

### Kết quả theo mã ca

| Mã ca | Đối chiếu |
|---|---|
| TC-CART-01 đến TC-CART-03 | Mở giỏ, thêm hai dòng được 160.000 đồng, xóa dòng thứ hai còn 100.000 đồng. |
| TC-CART-04 đến TC-CART-08 | Chặn số lượng sai, hàng hết hạn, ngừng bán và hết hàng. Làm trống xóa toàn bộ dòng và giữ giỏ đang mở. |
| TC-CART-09 | Sửa 4 gói còn 3, tổng giảm từ 200.000 xuống 150.000 đồng. |
| TC-CHECKOUT-01 đến TC-CHECKOUT-03 | Mỗi phương thức bán 3 gói từ tồn 12, tạo một đơn 150.000 đồng và còn 9. |
| TC-CHECKOUT-04 đến TC-CHECKOUT-05 | Bán vượt tồn bị chặn, giữ lựa chọn khi sửa hoặc thử lại. Tạo giỏ mới đặt lại Tiền mặt. |
| TC-CHECKOUT-06 đến TC-CHECKOUT-07 | Giá mới cho tổng 165.000 đồng. Mặt hàng vừa ngừng bán bị từ chối khi checkout. |
| TC-CHECKOUT-08 | Gọi dịch vụ và chèn lỗi trước commit. Tồn trở về 12, số đơn trở về ban đầu, giỏ còn 3 gói. |
| TC-CHECKOUT-09 | Hai phiên mua gói cuối. Một lượt tạo đơn, lượt còn lại báo tồn 0. |
| TC-CHECKOUT-10 | Phương thức thiếu hoặc lạ báo lỗi. Yêu cầu từ quản lý bị từ chối với HTTP 403. |
| TC-CHECKOUT-11 | Gọi hoàn tất đơn chưa thanh toán trực tiếp ở tầng dịch vụ. Salespoint trả lỗi, tồn vẫn 12. |

## Đối chiếu phân quyền và lịch sử đơn

- Quản lý gửi yêu cầu checkout nhận HTTP 403 trong TC-CHECKOUT-10. Quyền nhập kho của quản lý và việc chặn nhân viên được đối chiếu trong [minh chứng FR-02](../tv3work/MINH_CHUNG_FR01_FR02.md).
- Minh chứng FR-10 và FR-12 về lưu đơn, quyền xem chi tiết đơn và mở lại hóa đơn có trong [tài liệu đơn hàng](../tv3work/MINH_CHUNG_FR10_FR12.md).

## Kết quả kiểm thử tự động của các phân hệ khác

Lượt Maven trên bản sao mã nguồn ngày 28/12/2026 đạt **24/24 ca H2**, gồm 8 ca tài khoản, 6 ca sản phẩm, 4 ca tồn kho và 6 ca đơn hàng. Không có ca lỗi, thất bại hay bỏ qua.

# Bộ kịch bản kiểm thử giỏ hàng và thanh toán

Kết quả **20/20 ca đạt** gồm 9 ca giỏ hàng và 11 ca thanh toán. Mỗi ca ghi rõ dữ liệu, cách thực hiện, kết quả mong đợi, kết quả thực tế và ảnh theo mã ca. Hai ca TC-CHECKOUT-08 và TC-CHECKOUT-11 chạy trực tiếp ở tầng dịch vụ trên bản thử nghiệm H2.

[Ảnh minh chứng](minh-chung/README.md) · [Tải tệp Excel](testcase.xlsx) · [Phụ lục C](PHU_LUC_C_KIEM_THU.md)

## Giỏ hàng

### TC-CART-01 · Mở màn hình và tạo giỏ mới

**Mã yêu cầu** FR-07

**Tiền điều kiện** Đăng nhập bằng tài khoản nhân viên. Phiên chưa mở giỏ.

| Các bước test | Dữ liệu test |
|---|---|
| 1. Mở màn hình Bán hàng tại quầy. | Phiên chưa mở giỏ |
| 2. Bấm Tạo giỏ hàng mới. | — |

**Kết quả mong đợi** Ban đầu có nút tạo giỏ. Sau khi bấm, giỏ được mở và chưa có mặt hàng.

**Kết quả thực tế** Ban đầu hiện nút tạo giỏ. Sau khi bấm, hiện Đang mở giỏ và giỏ trống.

**Trạng thái** Pass

[Minh chứng 1](minh-chung/FR07-FR08/TC-CART-01-mo-man-hinh-va-tao-gio-moi-01-chua-mo-gio.png) · [Minh chứng 2](minh-chung/FR07-FR08/TC-CART-01-mo-man-hinh-va-tao-gio-moi-02-da-mo-gio.png)

### TC-CART-02 · Thêm hai mặt hàng và tính tổng

**Mã yêu cầu** FR-07, FR-08

**Tiền điều kiện** Hai sản phẩm đang bán, đủ tồn. Nhân viên đã mở trang bán hàng.

| Các bước test | Dữ liệu test |
|---|---|
| 1. Thêm CAT-01 vào giỏ và sửa số lượng thành 2. | CAT-01 × 2, 50.000 đ/gói |
| 2. Thêm DOG-02 vào giỏ và sửa số lượng thành 3. | DOG-02 × 3, 20.000 đ/gói |
| 3. Đối chiếu thành tiền từng dòng và tổng giỏ. | — |

**Kết quả mong đợi** Giỏ có hai dòng. Thành tiền là 100.000 đ và 60.000 đ. Tổng 160.000 đ.

**Kết quả thực tế** Hai dòng có thành tiền 100.000 đ và 60.000 đ. Tổng đúng 160.000 đ.

**Trạng thái** Pass

[Minh chứng 1](minh-chung/FR07-FR08/TC-CART-02-them-hai-mat-hang-va-tinh-tong.png)

### TC-CART-03 · Xóa một dòng trong giỏ

**Mã yêu cầu** FR-07, FR-08

**Tiền điều kiện** Giỏ có hai dòng CAT-01 và DOG-02, tổng 160.000 đ.

| Các bước test | Dữ liệu test |
|---|---|
| 1. Bấm biểu tượng xóa tại dòng DOG-02. | DOG-02 × 3 |
| 2. Kiểm tra dòng còn lại, số lượng và tổng. | CAT-01 × 2 |

**Kết quả mong đợi** Dòng DOG-02 biến mất. Còn 2 gói CAT-01, tổng 100.000 đ.

**Kết quả thực tế** Còn đúng dòng CAT-01 × 2, tổng 100.000 đ.

**Trạng thái** Pass

[Minh chứng 1](minh-chung/FR07-FR08/TC-CART-03-xoa-mot-dong-trong-gio.png)

### TC-CART-04 · Từ chối số lượng không hợp lệ

**Mã yêu cầu** FR-07, FR-08

**Tiền điều kiện** Giỏ đang có 2 gói CAT-01, tổng 100.000 đ.

| Các bước test | Dữ liệu test |
|---|---|
| 1. Nhập 0, gửi cập nhật và kiểm tra lỗi, số lượng, tổng. | 0 |
| 2. Nhập số âm, gửi cập nhật và kiểm tra lỗi, số lượng, tổng. | −2 |
| 3. Nhập số thập phân, gửi cập nhật và kiểm tra lỗi, số lượng, tổng. | 1.5 |

**Kết quả mong đợi** Mỗi lần hiện “Số lượng phải là số nguyên dương lớn hơn 0.”. Giỏ vẫn có 2 gói, tổng 100.000 đ.

**Kết quả thực tế** Cả ba lần báo lỗi số nguyên dương. Giỏ và tổng 100.000 đ giữ nguyên.

**Trạng thái** Pass

[Minh chứng 1](minh-chung/FR07-FR08/TC-CART-04-tu-choi-so-luong-khong-hop-le-01-so-0.png) · [Minh chứng 2](minh-chung/FR07-FR08/TC-CART-04-tu-choi-so-luong-khong-hop-le-02-so-am.png) · [Minh chứng 3](minh-chung/FR07-FR08/TC-CART-04-tu-choi-so-luong-khong-hop-le-03-so-le.png) · [Thông báo lỗi và tổng sau khi gửi](minh-chung/FR07-FR08/TC-CART-04-tu-choi-so-luong-khong-hop-le-04-thong-bao-va-gio-giu-nguyen.png)

### TC-CART-05 · Chặn thêm sản phẩm hết hạn

**Mã yêu cầu** FR-07

**Tiền điều kiện** Danh mục có sản phẩm đã quá hạn sử dụng.

| Các bước test | Dữ liệu test |
|---|---|
| 1. Tìm sản phẩm hết hạn trên trang bán hàng. | Một sản phẩm hết hạn |
| 2. Quan sát trạng thái và kiểm tra thao tác thêm. | — |

**Kết quả mong đợi** Hiện Hết hạn và nút Chặn bán. Sản phẩm không vào giỏ.

**Kết quả thực tế** Sản phẩm hết hạn bị chặn bán và không được thêm vào giỏ.

**Trạng thái** Pass

[Minh chứng 1](minh-chung/FR07-FR08/TC-CART-05-chan-them-san-pham-het-han.png)

### TC-CART-06 · Chặn thêm sản phẩm ngừng bán

**Mã yêu cầu** FR-07

**Tiền điều kiện** Danh mục có sản phẩm đang ngừng kinh doanh.

| Các bước test | Dữ liệu test |
|---|---|
| 1. Tìm sản phẩm ngừng bán. | Một sản phẩm ngừng bán |
| 2. Quan sát trạng thái và kiểm tra thao tác thêm. | — |

**Kết quả mong đợi** Hiện Ngừng bán và nút Chặn bán. Sản phẩm không vào giỏ.

**Kết quả thực tế** Sản phẩm ngừng bán bị chặn và không được thêm vào giỏ.

**Trạng thái** Pass

[Minh chứng 1](minh-chung/FR07-FR08/TC-CART-06-chan-them-san-pham-ngung-ban.png)

### TC-CART-07 · Chặn thêm sản phẩm hết hàng

**Mã yêu cầu** FR-07

**Tiền điều kiện** Danh mục có sản phẩm đang kinh doanh nhưng tồn 0.

| Các bước test | Dữ liệu test |
|---|---|
| 1. Tìm sản phẩm hết hàng. | Sản phẩm có tồn 0 |
| 2. Quan sát trạng thái và kiểm tra thao tác thêm. | — |

**Kết quả mong đợi** Hiện Hết hàng và nút Chặn bán. Sản phẩm không vào giỏ.

**Kết quả thực tế** Sản phẩm hết hàng bị chặn và không được thêm vào giỏ.

**Trạng thái** Pass

[Minh chứng 1](minh-chung/FR07-FR08/TC-CART-07-chan-them-san-pham-het-hang.png)

### TC-CART-08 · Làm trống giỏ hiện tại

**Mã yêu cầu** FR-07

**Tiền điều kiện** Giỏ đã mở và có ít nhất một dòng hàng.

| Các bước test | Dữ liệu test |
|---|---|
| 1. Bấm Làm trống. | Giỏ đang có hàng |
| 2. Kiểm tra danh sách dòng hàng và trạng thái giỏ. | — |

**Kết quả mong đợi** Xóa toàn bộ dòng hàng. Giỏ vẫn ở trạng thái đang mở.

**Kết quả thực tế** Các dòng hàng đã được xóa và giỏ vẫn mở.

**Trạng thái** Pass

[Minh chứng 1](minh-chung/FR07-FR08/TC-CART-08-lam-trong-gio-hien-tai.png)

### TC-CART-09 · Sửa số lượng từ 4 xuống 3

**Mã yêu cầu** FR-07, FR-08

**Tiền điều kiện** CAT-01 còn hàng và đã có trong giỏ.

| Các bước test | Dữ liệu test |
|---|---|
| 1. Nhập số lượng 4 và đối chiếu tổng. | CAT-01 × 4, 50.000 đ/gói |
| 2. Sửa số lượng còn 3. | CAT-01 × 3 |
| 3. Kiểm tra số lượng và tổng mới. | — |

**Kết quả mong đợi** Dòng hàng còn 3 gói. Tổng đổi từ 200.000 đ xuống 150.000 đ.

**Kết quả thực tế** Giỏ hiển thị 200.000 đ ở mức 4 gói và 150.000 đ ở mức 3 gói.

**Trạng thái** Pass

[Minh chứng 1](minh-chung/FR07-FR08/TC-CART-09-sua-so-luong-tu-4-xuong-3-01-4-goi.png) · [Minh chứng 2](minh-chung/FR09-FR11/TC-CART-09-sua-so-luong-tu-4-xuong-3-02-3-goi.png)

## Thanh toán

### TC-CHECKOUT-01 · Bán 3 gói bằng Tiền mặt

**Mã yêu cầu** FR-09, FR-11

**Tiền điều kiện** Nhân viên đã đăng nhập. Sản phẩm còn bán, tồn 12.

| Các bước test | Dữ liệu test |
|---|---|
| 1. Thêm 3 gói vào giỏ. | 3 gói × 50.000 đ, tồn ban đầu 12 |
| 2. Chọn Tiền mặt rồi xác nhận. | Tiền mặt |
| 3. Kiểm tra hóa đơn, tồn kho, giỏ và lựa chọn mặc định. | — |
| 4. Thử gửi lại yêu cầu xác nhận khi giỏ đã dọn. | Giỏ trống |

**Kết quả mong đợi** Có đúng một đơn hoàn tất, tổng 150.000 đ, ghi Tiền mặt. Tồn còn 9, giỏ được dọn và mặc định Tiền mặt. Xác nhận lại bị từ chối vì giỏ trống.

**Kết quả thực tế** Hóa đơn Tiền mặt 150.000 đ, tồn 12 → 9, đúng một đơn. Xác nhận lại bị từ chối; lượt mới mặc định Tiền mặt.

**Trạng thái** Pass

[Minh chứng 1](minh-chung/FR09-FR11/TC-CHECKOUT-01-ban-3-goi-bang-tien-mat-01-ton-ban-dau.png) · [Minh chứng 2](minh-chung/FR09-FR11/TC-CHECKOUT-01-ban-3-goi-bang-tien-mat-02-ton-truoc-ban.png) · [Minh chứng 3](minh-chung/FR09-FR11/TC-CHECKOUT-01-ban-3-goi-bang-tien-mat-03-thanh-cong.png) · [Minh chứng 4](minh-chung/FR09-FR11/TC-CHECKOUT-01-ban-3-goi-bang-tien-mat-04-hoa-don.png) · [Minh chứng 5](minh-chung/FR09-FR11/TC-CHECKOUT-01-ban-3-goi-bang-tien-mat-05-ton-sau-ban.png)

### TC-CHECKOUT-02 · Bán 3 gói bằng Chuyển khoản

**Mã yêu cầu** FR-09, FR-11

**Tiền điều kiện** Nhân viên đã đăng nhập. Sản phẩm còn bán, tồn 12.

| Các bước test | Dữ liệu test |
|---|---|
| 1. Thêm 3 gói vào giỏ. | 3 gói × 50.000 đ, tồn ban đầu 12 |
| 2. Chọn Chuyển khoản rồi xác nhận. | Chuyển khoản |
| 3. Kiểm tra hóa đơn, tồn kho, giỏ và lựa chọn mặc định. | — |
| 4. Thử gửi lại yêu cầu xác nhận khi giỏ đã dọn. | Giỏ trống |

**Kết quả mong đợi** Có đúng một đơn hoàn tất, tổng 150.000 đ, ghi Chuyển khoản. Tồn còn 9, giỏ được dọn và mặc định Tiền mặt. Xác nhận lại bị từ chối vì giỏ trống.

**Kết quả thực tế** Hóa đơn Chuyển khoản 150.000 đ, tồn 12 → 9, đúng một đơn. Xác nhận lại bị từ chối; lượt mới mặc định Tiền mặt.

**Trạng thái** Pass

[Minh chứng 1](minh-chung/FR09-FR11/TC-CHECKOUT-02-ban-3-goi-bang-chuyen-khoan.png)

### TC-CHECKOUT-03 · Bán 3 gói bằng Thẻ

**Mã yêu cầu** FR-09, FR-11

**Tiền điều kiện** Nhân viên đã đăng nhập. Sản phẩm còn bán, tồn 12.

| Các bước test | Dữ liệu test |
|---|---|
| 1. Thêm 3 gói vào giỏ. | 3 gói × 50.000 đ, tồn ban đầu 12 |
| 2. Chọn Thẻ rồi xác nhận. | Thẻ |
| 3. Kiểm tra hóa đơn, tồn kho, giỏ và lựa chọn mặc định. | — |
| 4. Thử gửi lại yêu cầu xác nhận khi giỏ đã dọn. | Giỏ trống |

**Kết quả mong đợi** Có đúng một đơn hoàn tất, tổng 150.000 đ, ghi Thẻ. Tồn còn 9, giỏ được dọn và mặc định Tiền mặt. Xác nhận lại bị từ chối vì giỏ trống.

**Kết quả thực tế** Hóa đơn Thẻ 150.000 đ, tồn 12 → 9, đúng một đơn. Xác nhận lại bị từ chối; lượt mới mặc định Tiền mặt.

**Trạng thái** Pass

[Minh chứng 1](minh-chung/FR09-FR11/TC-CHECKOUT-03-ban-3-goi-bang-the.png)

### TC-CHECKOUT-04 · Vượt tồn, sửa giỏ rồi thanh toán lại

**Mã yêu cầu** FR-09, FR-11

**Tiền điều kiện** Nhân viên đã đăng nhập. Sản phẩm còn 9 gói.

| Các bước test | Dữ liệu test |
|---|---|
| 1. Nhập số lượng 10. | Yêu cầu 10, tồn 9 |
| 2. Chọn Chuyển khoản rồi xác nhận. | Chuyển khoản |
| 3. Đọc lỗi và đối chiếu giỏ, tồn, số đơn và lựa chọn thanh toán. | — |
| 4. Sửa số lượng còn 3 rồi xác nhận lại. | 3 gói, Chuyển khoản |
| 5. Kiểm tra hóa đơn, tồn và số đơn mới. | — |

**Kết quả mong đợi** Lần đầu báo còn 9, yêu cầu 10. Giỏ giữ 10 và Chuyển khoản, tồn và số đơn giữ nguyên. Lần hai bán 3, tạo một đơn Chuyển khoản, tồn còn 6.

**Kết quả thực tế** Vượt tồn bị từ chối, giỏ giữ 10 và Chuyển khoản. Sửa còn 3, bán lại thành công; tồn còn 6 và thêm đúng một đơn.

**Trạng thái** Pass

[Minh chứng 1](minh-chung/FR09-FR11/TC-CHECKOUT-04-vuot-ton-sua-gio-roi-thanh-toan-lai-01-vuot-ton.png) · [Minh chứng 2](minh-chung/FR09-FR11/TC-CHECKOUT-04-vuot-ton-sua-gio-roi-thanh-toan-lai-02-lich-su.png) · [Minh chứng 3](minh-chung/FR09-FR11/TC-CHECKOUT-04-vuot-ton-sua-gio-roi-thanh-toan-lai-03-thu-lai.png)

### TC-CHECKOUT-05 · Giữ Thẻ khi sửa giỏ và đặt lại khi tạo giỏ mới

**Mã yêu cầu** FR-07, FR-09

**Tiền điều kiện** Nhân viên có giỏ đang mở, trong giỏ có một mặt hàng.

| Các bước test | Dữ liệu test |
|---|---|
| 1. Chọn Thẻ và tăng số lượng. | Thẻ, số lượng 1 → 2 |
| 2. Sửa số lượng rồi kiểm tra lựa chọn. | Số lượng 3 |
| 3. Làm trống giỏ rồi kiểm tra phương thức đang lưu trong phiên. | — |
| 4. Gửi yêu cầu tạo giỏ mới rồi kiểm tra phương thức mặc định. | — |

**Kết quả mong đợi** Sửa hoặc làm trống giỏ giữ Thẻ. Tạo giỏ mới đặt lại Tiền mặt.

**Kết quả thực tế** Giữ Thẻ khi tăng, sửa và làm trống giỏ. Yêu cầu tạo giỏ mới đặt lại Tiền mặt.

**Trạng thái** Pass

[Minh chứng 1](minh-chung/FR09-FR11/TC-CHECKOUT-05-giu-the-khi-sua-gio-va-dat-lai-khi-tao-gio-moi-01-giu-the.png) · [Minh chứng 2](minh-chung/FR09-FR11/TC-CHECKOUT-05-giu-the-khi-sua-gio-va-dat-lai-khi-tao-gio-moi-02-gio-moi.png)

### TC-CHECKOUT-06 · Tính theo giá mới và bỏ qua tổng tiền gửi kèm

**Mã yêu cầu** FR-08, FR-09

**Tiền điều kiện** Giỏ có 3 gói ở giá 50.000 đ. Có quyền sửa giá trong môi trường test.

| Các bước test | Dữ liệu test |
|---|---|
| 1. Đổi giá trong danh mục. | 50.000 → 55.000 đ/gói |
| 2. Gửi yêu cầu checkout bằng Thẻ với tổng tiền thử. | 3 gói, Thẻ, totalPrice = 1 |
| 3. Đối chiếu thẻ hóa đơn và đơn đã lưu. | — |

**Kết quả mong đợi** Thẻ hóa đơn và đơn đã lưu đều có tổng 165.000 đ.

**Kết quả thực tế** Sau khi giá đổi lên 55.000 đ, thẻ hóa đơn và đơn đã lưu đều là 165.000 đ dù yêu cầu gửi kèm tổng 1 đ.

**Trạng thái** Pass

[Minh chứng 1](minh-chung/FR09-FR11/TC-CHECKOUT-06-tinh-theo-gia-moi-va-bo-qua-tong-tien-gui-kem.png)

### TC-CHECKOUT-07 · Từ chối sản phẩm vừa ngừng bán

**Mã yêu cầu** FR-09, FR-11

**Tiền điều kiện** Nhân viên đã cho 3 gói vào giỏ khi sản phẩm còn bán. Tồn ban đầu 12.

| Các bước test | Dữ liệu test |
|---|---|
| 1. Dùng phiên quản lý chuyển mặt hàng sang ngừng bán. | Sản phẩm đã có trong giỏ, tồn 12 |
| 2. Dùng phiên nhân viên xác nhận thanh toán. | 3 gói, Tiền mặt |
| 3. Kiểm thông báo, tồn, số đơn và giỏ. | — |

**Kết quả mong đợi** Báo sản phẩm đã ngừng kinh doanh. Tồn vẫn 12, không thêm đơn và giỏ còn hàng.

**Kết quả thực tế** Từ chối món vừa ngừng bán. Giỏ còn 3 gói, tồn vẫn 12 và không thêm đơn.

**Trạng thái** Pass

[Minh chứng 1](minh-chung/FR09-FR11/TC-CHECKOUT-07-tu-choi-san-pham-vua-ngung-ban.png)

### TC-CHECKOUT-08 · Hoàn tác khi lỗi sau hoàn tất đơn

**Mã yêu cầu** FR-09, FR-11

**Tiền điều kiện** Môi trường test có cơ chế chèn lỗi sau khi hoàn tất đơn và trước commit. Tồn 12.

| Các bước test | Dữ liệu test |
|---|---|
| 1. Thêm 3 gói vào giỏ. | 3 gói, tồn 12 |
| 2. Bật cơ chế gây lỗi thử nghiệm. | Lỗi sau completeOrder và trước commit |
| 3. Xác nhận thanh toán. | Tiền mặt |
| 4. Đối chiếu tồn, số đơn và giỏ sau khi giao dịch bị hoàn tác. | — |

**Kết quả mong đợi** Trước hoàn tác thấy tồn 9 và thêm một đơn trong giao dịch. Sau lỗi, tồn về 12, không có đơn mới và giỏ còn 3 gói.

**Kết quả thực tế** Trước rollback: tồn 9 và có 1 đơn. Sau rollback: tồn 12, không còn đơn mới, giỏ giữ 3 gói. Kiểm tra qua lời gọi dịch vụ trong giao dịch thử.

**Trạng thái** Pass

[Minh chứng 1](minh-chung/FR09-FR11/TC-CHECKOUT-08-hoan-tac-khi-loi-sau-hoan-tat-don.png)

### TC-CHECKOUT-09 · Hai nhân viên cùng mua gói cuối

**Mã yêu cầu** FR-09, FR-11

**Tiền điều kiện** Kho còn 1 gói. Hai tài khoản nhân viên đăng nhập ở hai phiên riêng.

| Các bước test | Dữ liệu test |
|---|---|
| 1. Mỗi phiên nhân viên thêm 1 gói. | Hai phiên, mỗi giỏ 1 gói, tồn chung 1 |
| 2. Hai phiên xác nhận gần như cùng lúc. | Tiền mặt |
| 3. Đối chiếu hai phản hồi, tồn cuối và số đơn mới. | — |

**Kết quả mong đợi** Một phiên có hóa đơn, phiên kia báo còn 0. Tồn cuối bằng 0 và có đúng một đơn mới.

**Kết quả thực tế** Hai phiên gửi gần đồng thời. Một hóa đơn, một lỗi còn 0, tồn cuối 0 và số đơn tăng một.

**Trạng thái** Pass

[Minh chứng 1](minh-chung/FR09-FR11/TC-CHECKOUT-09-hai-nhan-vien-cung-mua-goi-cuoi-01-phien-1.png) · [Minh chứng 2](minh-chung/FR09-FR11/TC-CHECKOUT-09-hai-nhan-vien-cung-mua-goi-cuoi-02-phien-2.png)

### TC-CHECKOUT-10 · Từ chối phương thức rỗng, mã lạ và vai trò quản lý

**Mã yêu cầu** FR-09

**Tiền điều kiện** Có giỏ chứa hàng. Tồn 12. Có phiên nhân viên và phiên quản lý.

| Các bước test | Dữ liệu test |
|---|---|
| 1. Gửi yêu cầu checkout với phương thức rỗng bằng tài khoản nhân viên. | paymentType rỗng |
| 2. Gửi yêu cầu checkout với mã lạ bằng tài khoản nhân viên. | UNKNOWN |
| 3. Gửi yêu cầu checkout bằng tài khoản quản lý. | CASH, vai trò quản lý |
| 4. Đối chiếu các phản hồi, tồn và số đơn. | Tồn ban đầu 12 |

**Kết quả mong đợi** Mã rỗng báo chọn phương thức. Mã lạ báo không hợp lệ. Quản lý nhận HTTP 403. Tồn và số đơn giữ nguyên.

**Kết quả thực tế** Mã trống và mã lạ hiển thị hai lỗi tương ứng. Quản lý bị từ chối (HTTP 403). Tồn giữ nguyên 12, không thêm đơn.

**Trạng thái** Pass

[Minh chứng 1](minh-chung/FR09-FR11/TC-CHECKOUT-10-tu-choi-phuong-thuc-rong-ma-la-va-vai-tro-quan-ly-01-ma-rong.png) · [Minh chứng 2](minh-chung/FR09-FR11/TC-CHECKOUT-10-tu-choi-phuong-thuc-rong-ma-la-va-vai-tro-quan-ly-02-ma-la.png) · [Minh chứng 3](minh-chung/FR09-FR11/TC-CHECKOUT-10-tu-choi-phuong-thuc-rong-ma-la-va-vai-tro-quan-ly-03-quan-ly.png)

### TC-CHECKOUT-11 · Từ chối hoàn tất đơn chưa thanh toán

**Mã yêu cầu** FR-09, FR-11

**Tiền điều kiện** Môi trường test cho phép gọi thao tác hoàn tất đơn trực tiếp qua Salespoint. Tồn 12.

| Các bước test | Dữ liệu test |
|---|---|
| 1. Tạo đơn và thêm một dòng hàng. | Đơn chưa thanh toán, 3 gói, Tiền mặt, tồn 12 |
| 2. Gọi hoàn tất khi đơn chưa được ghi nhận thanh toán. | — |
| 3. Kiểm tra lỗi và lượng tồn. | — |

**Kết quả mong đợi** Salespoint từ chối hoàn tất với OrderCompletionFailure. Tồn vẫn 12.

**Kết quả thực tế** Salespoint trả OrderCompletionFailure khi gọi hoàn tất đơn chưa thanh toán. Tồn vẫn 12.

**Trạng thái** Pass

[Minh chứng 1](minh-chung/FR09-FR11/TC-CHECKOUT-11-tu-choi-hoan-tat-don-chua-thanh-toan.png)

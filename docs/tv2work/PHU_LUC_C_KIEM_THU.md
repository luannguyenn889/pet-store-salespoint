# Phụ lục C · Kiểm thử và kết quả mục 6.4

Kết quả ghi nhận ngày 23/12/2026. Bộ kiểm thử Maven chạy trên bản tích hợp [`25cad02`](https://github.com/luannguyenn889/pet-store-salespoint/commit/25cad0208a814ce02a00071239ceedeff03852f2) bằng Java 21.0.12.1 và Maven 3.10.0, với H2 và MySQL 8.0.45. Lượt kiểm thử giao diện và đối chiếu phpMyAdmin dùng schema `petshop_salespoint` trên XAMPP (MariaDB 10.11.16), với dữ liệu demo của cả nhóm.

## Kiểm thử tự động

Lệnh chạy tại thư mục Maven. Các ca MySQL dùng kết nối nội bộ 127.0.0.1:33307 và mỗi bộ tự tạo schema kiểm thử.

```powershell
mvn -B "-Dstyle.color=never" "-DargLine=-XX:ActiveProcessorCount=4" "-Dtest=*Test,*MySqlIT" test
```

| Nhóm test | Hệ CSDL | Đạt | Chưa đạt | Bỏ qua |
|---|---|---:|---:|---:|
| AccountSecurityTest | H2 | 7 | 0 | 0 |
| CartControllerTest | H2 | 9 | 0 | 0 |
| CatalogManagementTest | H2 | 5 | 0 | 0 |
| CheckoutControllerTest | H2 | 10 | 0 | 0 |
| InventoryManagementTest | H2 | 4 | 0 | 0 |
| OrderFlowAndHistoryTest | H2 | 5 | 0 | 0 |
| AccountSecurityMySqlIT | MySQL | 8 | 0 | 0 |
| OrderFlowAndHistoryMySqlIT | MySQL | 7 | 0 | 0 |
| **Tổng lượt chạy** | | **55** | **0** | **0** |

Maven báo `BUILD SUCCESS`. Hai bộ MySQL có ca chạy lại quy tắc đã thử trên H2. Tổng 55 là số lượt chạy Maven trên cả hai hệ CSDL. [Tổng hợp kết quả Maven và ảnh kiểm thử](minh-chung/README.md#tổng-hợp-kết-quả)

## Ma trận ca thử

| Mã | FR hoặc quy tắc | Cách thử | Kết quả thực tế | Nguồn |
|---|---|---|---|---|
| C01 | FR-07 | Mở giỏ, thêm hai dòng, sửa rồi xóa dòng DOG-02 | Đạt. Giỏ hiển thị đúng dòng còn lại. | MC-01–04 |
| C02 | FR-07, BR-02, BR-03 | Số 0, âm, lẻ. Thử hàng hết hạn, ngừng bán và hết hàng | Đạt. Báo lỗi, giỏ giữ nguyên trong cả sáu ca. | MC-05–10 |
| C03 | FR-08, BR-04 | Hai dòng 2 × 50.000 và 3 × 20.000. Xóa dòng thứ hai. Đổi 4 gói còn 3. | Đạt. 160.000 → 100.000, 200.000 → 150.000 đồng. | MC-03–04, MC-12, MC-15 |
| C04 | FR-08, BR-04 | Gửi tổng client 1, đổi giá danh mục lên 55.000 trước khi mua 3 | Đạt. Đơn và thẻ xác nhận đều 165.000 đồng. | CheckoutControllerTest.pricesFromCatalogAndIgnoresClientTotal |
| C05 | FR-09, FR-11 | Tiền mặt, Chuyển khoản, Thẻ. Mỗi ca bán 3 từ tồn 12 | Đạt. Mỗi phương thức lưu đúng, tồn 12 → 9. Gửi lại trên giỏ đã dọn không tạo thêm đơn. | `CheckoutControllerTest.completesOrderAndDeductsStockExactlyOnce` cho cả ba phương thức. MC-13–18 ghi lại lượt bán Tiền mặt. |
| C06 | FR-09, BR-06, FR-11 | Thử bán 10 khi còn 9 | Đạt. Báo còn 9, giỏ giữ 10, dữ liệu giữ một đơn và tồn 9. | MC-19–20, MC-24 và CheckoutControllerTest |
| C07 | FR-09, FR-11 | Ném lỗi sau completeOrder trên endpoint thật trong hệ kiểm thử | Đạt. Tồn giảm trong transaction rồi quay về 12, không có đơn mới, giỏ giữ 3. | [MC-26](minh-chung/KIEM-THU-GIT/MC-26-intellij-checkout-10-ca.png) và `CheckoutControllerTest.rollsBackStockAndOrderWhenFailureOccursAfterCompletion` |
| C08 | FR-09, FR-11 | Hai nhân viên cùng mua đơn vị cuối | Đạt trên H2. Một đơn hoàn tất, một ca bị từ chối, tồn 0. | CheckoutControllerTest.onlyOneCashierCanSellLastUnit |
| C09 | FR-09 | Giỏ trống, phương thức thiếu/sai, sản phẩm ngừng bán sau khi thêm, yêu cầu hoàn tất đơn chưa thanh toán | Đạt. Từ chối và giữ kho. Ca giỏ trống được kiểm tra bằng cách gửi lại yêu cầu sau khi bán thành công. | `CheckoutControllerTest` |
| C10 | FR-02, FR-12 | MANAGER gửi checkout, STAFF truy cập nhập kho, staff2 mở đơn của staff | Đạt. Các yêu cầu trái vai trò hoặc quyền sở hữu trả 403. | `AccountSecurityTest`, `CheckoutControllerTest`, `OrderFlowAndHistoryTest` và MC-21–23 |
| C11 | FR-10, FR-12 | Đối chiếu mã đơn, dòng hàng, giá và tồn trong phpMyAdmin, rồi mở lại đơn sau khi khởi động lại ứng dụng | Đạt. Cùng hóa đơn 150.000 đồng, tồn 9, một đơn hoàn tất. | MC-25, MC-29 |

### Lỗi phát hiện và xử lý trong tích hợp

- Mapping xem trước trùng controller thật sau khi ghép. Gỡ các mapping đã có chức năng thay thế.
- Fixture của test kế thừa trên MySQL trùng SKU. Đổi SKU ở hai ca MySQL riêng, giữ kiểm tra lưu đơn và thiếu tồn.
- Truy cập dòng đơn lazy trong test checkout cần transaction đọc. Đặt assertion trong TransactionTemplate và chạy lại cả bộ.
- Lỗi mô phỏng sau completeOrder được chèn vào đối tượng test nằm bên trong proxy. Chạy qua endpoint để đo cả giá trị tạm thời và dữ liệu sau rollback.

Ảnh lỗi nghiệp vụ ở giao diện sử dụng dữ liệu demo tích hợp. Lỗi chủ động và bán đồng thời được đo bằng bộ kiểm thử, với kết quả Maven đi kèm.

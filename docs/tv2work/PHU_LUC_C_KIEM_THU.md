# Phụ lục C · Kiểm thử và kết quả mục 6.4

Bảng kết quả ghi theo từng lượt chạy. Lượt tích hợp mới nhất được đối chiếu ngày 27/12/2026. Bộ kiểm thử Maven chạy trên bản tích hợp [`25cad02`](https://github.com/luannguyenn889/pet-store-salespoint/commit/25cad0208a814ce02a00071239ceedeff03852f2) bằng Java 21.0.12.1 và Maven 3.10.0, với H2 và MySQL 8.0.45. Lượt kiểm thử giao diện và đối chiếu phpMyAdmin dùng schema `petshop_salespoint` trên XAMPP (MariaDB 10.11.16), với dữ liệu demo của cả nhóm.

## Kiểm thử tự động

### Lượt chạy ngày 27/12/2026 · H2 và MySQL

Bộ kiểm thử tích hợp đạt **61/61 lượt**, gồm **44/44 ca trên H2** và **17/17 ca trên MySQL 8.0.45**, với 0 thất bại, 0 lỗi và 0 lượt bỏ qua.

| Thành viên | Các bộ trên H2 | Các bộ trên MySQL 8.0.45 | Tổng lượt đạt |
|---|---|---|---:|
| TV1 | CatalogManagementTest (6), InventoryManagementTest (4) | | **10/10** |
| TV2 | CartControllerTest (9), CheckoutControllerTest (11) | | **20/20** |
| TV3 | AccountSecurityTest (8), OrderFlowAndHistoryTest (6) | AccountSecurityMySqlIT (9), OrderFlowAndHistoryMySqlIT (8) | **31/31** |
| **Tổng** | **44/44** | **17/17** | **61/61** |

Lệnh Maven dùng `-Dtest=*Test,*MySqlIT` với Java 21. Hai bộ MySQL được chạy trên cổng 33307 và dùng schema kiểm thử riêng. Hai ca TV2 được nêu trong báo cáo là giữ phương thức thanh toán khi thử lại và xử lý hai nhân viên đồng thời bán sản phẩm cuối. [Bản tích hợp dùng để kiểm chứng](https://github.com/luannguyenn889/pet-store-salespoint/commit/2c1ed5ad31a19140f1fbadc729f099b243c91c83)

### Lượt chạy ngày 25/12/2026 · H2

Lượt `mvn test` trên bản tích hợp sau khi bổ sung giữ phương thức thanh toán đạt **42/42 ca**, gồm **20/20 ca của TV2**, với 0 thất bại, 0 lỗi và 0 lượt bỏ qua.

| Thành viên | Bộ kiểm thử | Kết quả trên H2 |
|---|---|---:|
| TV1 | CatalogManagementTest (5), InventoryManagementTest (4) | **9/9** |
| TV2 | CartControllerTest (9), CheckoutControllerTest (11) | **20/20** |
| TV3 | AccountSecurityTest (8), OrderFlowAndHistoryTest (5) | **13/13** |
| **Tổng** | 6 bộ kiểm thử trên H2 | **42/42** |

[Bản tích hợp dùng để chạy thử](https://github.com/luannguyenn889/pet-store-salespoint/commit/d5f0d181464f531082f11c7257528448b7d20e41)

### Lượt chạy ngày 23/12/2026 · H2 và MySQL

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
| C07 | FR-09, FR-11 | Ném lỗi sau completeOrder trên endpoint thật trong hệ kiểm thử | Đạt. Tồn giảm trong transaction rồi quay về 12, không có đơn mới, giỏ giữ 3. | [MC-26](minh-chung/KIEM-THU-GIT/MC-26-intellij-checkout-11-ca.png) và `CheckoutControllerTest.rollsBackStockAndOrderWhenFailureOccursAfterCompletion` |
| C08 | FR-09, FR-11 | Hai phiên nhân viên cùng xác nhận mua khi kho còn đúng một sản phẩm | Đạt trên H2. Một đơn hoàn tất, yêu cầu còn lại báo tồn 0, số đơn tăng đúng một và tồn cuối bằng 0. | CheckoutControllerTest.onlyOneCashierCanSellLastUnit |
| C09 | FR-09 | Giỏ trống, phương thức thiếu/sai, sản phẩm ngừng bán sau khi thêm, yêu cầu hoàn tất đơn chưa thanh toán | Đạt. Từ chối và giữ kho. Ca giỏ trống được kiểm tra bằng cách gửi lại yêu cầu sau khi bán thành công. | `CheckoutControllerTest` |
| C10 | FR-02, FR-12 | MANAGER gửi checkout, STAFF truy cập nhập kho, staff2 mở đơn của staff | Đạt. Các yêu cầu trái vai trò hoặc quyền sở hữu trả 403. | `AccountSecurityTest`, `CheckoutControllerTest`, `OrderFlowAndHistoryTest` và MC-21–23 |
| C11 | FR-10, FR-12 | Đối chiếu mã đơn, dòng hàng, giá và tồn trong phpMyAdmin, rồi mở lại đơn sau khi khởi động lại ứng dụng | Đạt. Cùng hóa đơn 150.000 đồng, tồn 9, một đơn hoàn tất. | MC-25, MC-29 |
| C12 | FR-09 | Chọn Chuyển khoản, xác nhận khi vượt tồn rồi sửa giỏ để thử lại. Thử Thẻ khi sửa giỏ. | Đạt trên H2. Lựa chọn giữ nguyên khi lỗi hoặc sửa giỏ. Bán thành công hoặc tạo giỏ mới đặt lại Tiền mặt. | [CheckoutControllerTest](../../petshopsalepoint/src/test/java/org/example/checkout/CheckoutControllerTest.java) · rejectsTenWhenNineRemainAndKeepsCart · cartEditsRememberSelectedPaymentAndNewCartResetsIt · completesOrderAndDeductsStockExactlyOnce |

### Lỗi phát hiện và xử lý trong tích hợp

- Mapping xem trước trùng controller thật sau khi ghép. Gỡ các mapping đã có chức năng thay thế.
- Fixture của test kế thừa trên MySQL trùng SKU. Đổi SKU ở hai ca MySQL riêng, giữ kiểm tra lưu đơn và thiếu tồn.
- Truy cập dòng đơn lazy trong test checkout cần transaction đọc. Đặt assertion trong TransactionTemplate và chạy lại cả bộ.
- Lỗi mô phỏng sau completeOrder được chèn vào đối tượng test nằm bên trong proxy. Chạy qua endpoint để đo cả giá trị tạm thời và dữ liệu sau rollback.

Ảnh lỗi nghiệp vụ ở giao diện sử dụng dữ liệu demo tích hợp. Lỗi chủ động và bán đồng thời được đo bằng bộ kiểm thử, với kết quả Maven đi kèm.

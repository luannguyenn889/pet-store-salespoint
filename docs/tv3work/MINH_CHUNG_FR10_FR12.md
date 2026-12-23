# Minh chứng lưu đơn và tra cứu lịch sử bán hàng

**FR-10 · FR-12 | 23/12/2026 | Nhánh feature/order-history | Commit beef07d**

Đợt kiểm tra dùng MySQL 8.0.45 riêng và ba phiên đăng nhập trên Chrome. Hai đơn mẫu được tạo bằng phương thức createAndCompleteOrder của [OrderService](../../petshopsalepoint/src/main/java/org/example/order/OrderService.java). Các ảnh tra cứu được chụp từ ứng dụng đang chạy. Chưa kiểm tra thao tác bán từ màn hình giỏ hàng của nhóm.

| Đơn | Người bán | Sản phẩm | Thanh toán | Tổng tiền |
|---|---|---|---|---:|
| F146DE0D | staff | 3 gói Pate Mèo Cá Ngừ × 50.000 đồng | Chuyển khoản | 150.000 đồng |
| 5F7DE2D8 | staff2 | 2 Bóng Cao Su Gai × 30.000 đồng | Tiền mặt | 60.000 đồng |

## FR-10 · Ghi nhận giao dịch

### MC-14 · Lưu đơn thành công

[Đối chiếu kết quả lưu đơn](minh-chung/FR10-FR12/MC-14-luu-don.txt). Đơn F146DE0D có trạng thái COMPLETED, người bán là staff. Tồn đầu kỳ thử là 12 gói, sau khi bán 3 gói còn 9. Hóa đơn hiển thị ở MC-18.

### MC-15 · Đối chiếu dữ liệu MySQL

[Kết quả truy vấn ba bảng](minh-chung/FR10-FR12/MC-15-truy-van-mysql.txt). Bảng orders ghi hai đơn hoàn tất. Bảng order_line lưu số lượng và thành tiền từng dòng. Bảng orders_order_lines nối đúng mã đơn với mã dòng hàng. Khi cập nhật ERD, cần thể hiện bảng nối nếu vẽ ở mức vật lý.

## FR-12 · Tra cứu và phân quyền

### MC-16 · Quản lý xem toàn bộ đơn

Tài khoản manager mở /orders và thấy cả hai mã đơn do hai nhân viên khác nhau tạo.

![Lịch sử của quản lý](minh-chung/FR10-FR12/MC-16-manager.png)

### MC-17 · Mỗi nhân viên chỉ thấy đơn mình bán

Cùng mở /orders, staff thấy đơn F146DE0D, còn staff2 thấy đơn 5F7DE2D8. Đã kiểm tra cả sự hiện diện của đơn được phép xem và sự vắng mặt của đơn còn lại trong HTML.

![Danh sách của staff](minh-chung/FR10-FR12/MC-17-staff.png)

![Danh sách của staff2](minh-chung/FR10-FR12/MC-17b-staff2.png)

### MC-18 · Xem chi tiết hóa đơn

Nhân viên staff mở đơn của mình. Trang chi tiết hiển thị mã đơn, thời gian, nhân viên, phương thức thanh toán, số lượng, đơn giá và tổng tiền.

![Hóa đơn chuyển khoản 150.000 đồng](minh-chung/FR10-FR12/MC-18-chi-tiet.png)

### MC-19 · Truy cập đơn của nhân viên khác

Khi staff2 mở trực tiếp đường dẫn đến đơn F146DE0D của staff, máy chủ trả HTTP 403. [Nhật ký phiên, đường dẫn và mã HTTP](minh-chung/FR10-FR12/MC-19-20-http.txt) cho thấy cùng đường dẫn đó trả 200 với staff.

![Từ chối xem đơn của nhân viên khác](minh-chung/FR10-FR12/MC-19-tu-choi.png)

### MC-20 · Mã đơn không tồn tại

Quản lý mở một mã đơn không tồn tại. Máy chủ trả HTTP 404. [Đối chiếu mã phản hồi](minh-chung/FR10-FR12/MC-19-20-http.txt).

![Trang không tìm thấy đơn](minh-chung/FR10-FR12/MC-20-khong-ton-tai.png)

## Kiểm tra tính nhất quán của dữ liệu

### MC-21 · Giá lúc bán được giữ nguyên

Sau khi đổi giá sản phẩm từ 50.000 lên 99.000 đồng, đơn F146DE0D vẫn ghi đơn giá 50.000 đồng và thành tiền 150.000 đồng. [Giá danh mục và giá trên đơn](minh-chung/FR10-FR12/MC-21-doi-gia.txt).

![Đơn cũ sau khi cập nhật giá](minh-chung/FR10-FR12/MC-21-gia-cu.png)

### MC-22 · Đọc lại đơn sau khi khởi động lại ứng dụng

Đóng Spring Boot và mở lại ứng dụng trong cùng tiến trình Java, dùng lại cơ sở dữ liệu MySQL thử nghiệm. Đăng nhập lại bằng staff trong phiên trình duyệt mới. [Nhật ký hai lần mở ứng dụng](minh-chung/FR10-FR12/MC-22-doi-chieu.txt) cho thấy mã đơn, tổng tiền và tồn 9 gói vẫn đúng. Giá danh mục mới là 99.000 đồng. Cơ sở dữ liệu tạm đã được dọn sau khi chụp.

![Chi tiết đơn sau khi mở lại ứng dụng](minh-chung/FR10-FR12/MC-22-khoi-dong-lai.png)

## Kiểm thử và lịch sử phát triển

### MC-23 · Kết quả kiểm thử tự động

[Kết quả Maven theo từng ca](minh-chung/FR10-FR12/MC-23-maven.txt). Bộ H2 đạt 5/5 và bộ MySQL đạt 7/7. Có 5 ca chạy trên cả hai hệ quản trị. Hai ca riêng của MySQL kiểm tra lưu dữ liệu và trường hợp bán vượt tồn. Khi thử bán 5 món trong lúc kho chỉ còn 2, giao dịch bị từ chối, tồn vẫn là 2.

- [Bộ kiểm thử dùng chung](../../petshopsalepoint/src/test/java/org/example/order/OrderFlowAndHistoryTest.java)
- [Kiểm thử MySQL](../../petshopsalepoint/src/test/java/org/example/order/OrderFlowAndHistoryMySqlIT.java)

### MC-24 · Lịch sử Git

[Commit và các tệp liên quan](minh-chung/FR10-FR12/MC-24-git.txt). Commit beef07d có trên nhánh feature/order-history và origin/feature/order-history. Tại thời điểm kiểm tra, tệp OrderFlowAndHistoryMySqlIT.java chưa được Git theo dõi và không thuộc commit này.

## Cách dùng trong báo cáo

Đưa ảnh MC-16 đến MC-18 vào mục 6.3. Dùng MC-14, MC-15 và MC-19 đến MC-23 cho mục 6.4. Dùng MC-24 cho phụ lục D. Sau khi ghép giỏ hàng, cần bổ sung một lượt bán trên giao diện từ lúc chọn hàng tới khi mở được đơn vừa tạo.

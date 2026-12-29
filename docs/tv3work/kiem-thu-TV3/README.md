# Kiểm thử TV3 – Nguyễn Hồ Thế Luân

Ngày 27/12/2026, 31/31 lượt đạt. 14 kịch bản chung chạy trên H2 và MySQL 8.0.45, 3 kịch bản chỉ chạy trên MySQL. Các mã LT giữ nguyên theo D04 của nhóm.

[Kịch bản](BO_KICH_BAN_KIEM_THU.md) · [Excel](testcase.xlsx) · [Word](Kich-ban-TV3.docx) · [PDF](Kich-ban-TV3.pdf) · [Minh chứng](minh-chung/)

## Kết quả theo lớp

| Lớp và kết quả | CSDL | Đạt | Mã Java |
|---|---|---:|---|
| [AccountSecurityTest](minh-chung/AccountSecurityTest.txt) | H2 | 8/8 | [Nguồn](../../../petshopsalepoint/src/test/java/org/example/account/AccountSecurityTest.java) |
| [AccountSecurityMySqlIT](minh-chung/AccountSecurityMySqlIT.txt) | MySQL | 9/9 | [Nguồn](../../../petshopsalepoint/src/test/java/org/example/account/AccountSecurityMySqlIT.java) |
| [OrderFlowAndHistoryTest](minh-chung/OrderFlowAndHistoryTest.txt) | H2 | 6/6 | [Nguồn](../../../petshopsalepoint/src/test/java/org/example/order/OrderFlowAndHistoryTest.java) |
| [OrderFlowAndHistoryMySqlIT](minh-chung/OrderFlowAndHistoryMySqlIT.txt) | MySQL | 8/8 | [Nguồn](../../../petshopsalepoint/src/test/java/org/example/order/OrderFlowAndHistoryMySqlIT.java) |



## Chạy lại

Mở PowerShell trong petshopsalepoint, dùng JDK 21 và Maven. Chọn một lệnh bên dưới. Với MySQL, cấu hình DB_URL trỏ tới localhost hoặc 127.0.0.1, DB_USERNAME và DB_PASSWORD. Tài khoản cần quyền tạo và xóa cơ sở dữ liệu thử tạm.

~~~powershell
# 14 lượt H2
mvn test "-Dtest=AccountSecurityTest,OrderFlowAndHistoryTest"
# 17 lượt MySQL
mvn test "-Dtest=AccountSecurityMySqlIT,OrderFlowAndHistoryMySqlIT"
# Toàn bộ 31 lượt TV3
mvn test "-Dtest=AccountSecurityTest,AccountSecurityMySqlIT,OrderFlowAndHistoryTest,OrderFlowAndHistoryMySqlIT"
~~~

## Phạm vi minh chứng

Các tệp TXT theo lớp trích từ XML Surefire. [Kết quả nhóm](minh-chung/maven-61.txt) gồm 61 lượt, trong đó có 31 lượt của TV3. Ảnh và bản PDF từ đợt demo có thể dùng đơn hàng khác. Kịch bản không kèm ảnh được đối chiếu bằng phương thức Java và kết quả tự động.

[FR-01 và FR-02](../MINH_CHUNG_FR01_FR02.md) · [FR-10 và FR-12](../MINH_CHUNG_FR10_FR12.md) · [EX-07](../EX07.md)

Bảy tình huống EX-07 gồm cả kiểm tra trình duyệt, không cộng thêm vào 31 lượt Maven. Hai lần mở hóa đơn kiểm tra nội dung và nút in. Bản PDF mẫu do Chrome xuất là minh chứng riêng.

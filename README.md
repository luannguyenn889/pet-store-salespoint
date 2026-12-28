# Pet Shop Salespoint — Hệ thống Quản lý Bán hàng Cửa hàng Đồ dùng Thú cưng

Đồ án kết thúc học phần **Phát triển phần mềm hướng đối tượng (OOSD)** — **Nhóm 11 — Đề tài số 11**: Xây dựng ứng dụng web quản lý bán hàng cho cửa hàng đồ dùng thú cưng (thức ăn, đồ chơi, phụ kiện) sử dụng **Salespoint Framework 10.0.0**.

---

## 1. Công nghệ sử dụng

| Thành phần | Công nghệ |
| :--- | :--- |
| **Ngôn ngữ** | Java 21 (LTS) |
| **Framework nền tảng** | Spring Boot 3.3.4, Salespoint Framework 10.0.0 |
| **Giao diện (UI)** | Thymeleaf + Thymeleaf Spring Security 6 Extras + CSS (`@media print`) |
| **Cơ sở dữ liệu & ORM** | MySQL 8.0.45 (MySQL Connector/J JDBC), Spring Data JPA & Hibernate 6.5.3 |
| **Bảo mật** | Spring Security 6 + Salespoint `UserAccountManagement` (BCrypt) |
| **Quản lý build & Test** | Apache Maven 3.9+, JUnit 5, Spring Boot Test (H2 & MySQL IT) |

---

## 2. Tính năng đã hoàn thiện

- **Trang tổng quan Dashboard (`/`):** Hiển thị số liệu thực từ MySQL (sản phẩm đang bán, doanh thu hôm nay, cảnh báo tồn thấp/hết hàng, cảnh báo hạn sử dụng và thống kê đơn hàng theo quyền đăng nhập — phạm vi tổng quan vận hành, không đăng ký làm mở rộng chính thức `EX-02` thống kê doanh thu cơ bản hay `EX-03` cảnh báo tồn kho thấp; hai mở rộng chính thức là `EX-04` và `EX-07`).
- **Đăng nhập & Phân quyền (FR-01, FR-02):** Hai vai trò `ROLE_MANAGER` (Quản lý) và `ROLE_STAFF` (Nhân viên bán hàng), kiểm tra validation đăng nhập (`LoginValidationFilter`) và phân quyền phía máy chủ (`SecurityConfig` + `@PreAuthorize`), trả HTTP 403 khi truy cập trái quyền.
- **Quản lý danh mục sản phẩm thú cưng (FR-03, FR-04):** Thêm, sửa, ngừng kinh doanh (`POST /products/{id}/deactivate`) và mở bán lại (`POST /products/{id}/reactivate`), không xóa cứng sản phẩm để bảo toàn lịch sử đơn hàng (BR-08). Hỗ trợ thuộc tính đặc thù: mã SKU duy nhất, nhóm hàng (`FOOD`, `TOY`, `ACCESSORY`), loại thú cưng, trọng lượng tịnh, hạn sử dụng.
- **Tìm kiếm & lọc theo thuộc tính đặc thù (EX-04):** Tìm theo tên/SKU kết hợp lọc theo loại thú cưng (`DOG`, `CAT`, `BIRD`, `FISH`, `SMALL_PET`, `ALL`), nhóm sản phẩm và trạng thái kinh doanh.
- **Quản lý tồn kho & Nhập hàng (FR-05, FR-06):** Theo dõi tồn kho bằng `UniqueInventory` của Salespoint và lưu lịch sử phiếu nhập kho (`StockReceipt`, BR-12).
- **Bán hàng tại quầy & Giỏ hàng (FR-07 → FR-11):** Lập giỏ hàng (`Cart`) theo phiên, tính thành tiền và tổng tiền phía máy chủ (BR-04), chặn hàng ngừng bán/hết hạn/vượt tồn (BR-02, BR-03, BR-05, BR-06), xác nhận thanh toán mô phỏng (`Tiền mặt`, `Chuyển khoản`, `Thẻ`), lưu đơn và trừ tồn trong cùng giao dịch `@Transactional` (BR-07).
- **Tra cứu lịch sử đơn hàng (FR-12):** Quản lý xem toàn bộ đơn hoàn tất; nhân viên chỉ xem đơn của mình và bị chặn HTTP 403 khi truy cập đơn người khác (BR-10); giữ nguyên tên và đơn giá tại thời điểm bán (BR-08).
- **In hoặc xuất hóa đơn (EX-07):** Từ trang chi tiết hóa đơn (`/orders/{id}`), hỗ trợ nút **In hóa đơn / Lưu PDF** (`window.print()` kết hợp CSS `@media print`) chỉ áp dụng cho đơn `COMPLETED` trong đúng phạm vi quyền `BR-10` (BR-13).

---

## 3. Phân công thành viên (Nhóm 11)

| STT | Họ và tên sinh viên | MSSV | Phạm vi phụ trách |
| :---: | :--- | :---: | :--- |
| 1 | Trần Minh Vương | 4651050329 | TV1: Danh mục sản phẩm, tồn kho, nhập hàng & bộ lọc đặc thù (`FR-03–FR-06`, `EX-04`) |
| 2 | Trương Thị Thùy Trang | 4651050283 | TV2: Giỏ hàng, tính tiền, xác nhận bán & cập nhật tồn kho (`FR-07, FR-08, FR-09, FR-11`) |
| 3 | Nguyễn Hồ Thế Luân | 4651050387 | TV3: Tài khoản, phân quyền, lưu & tra cứu đơn, in/xuất hóa đơn (`FR-01, FR-02, FR-10, FR-12, EX-07`), giao diện & kiểm thử H2/MySQL |

---

## 4. Yêu cầu môi trường & Hướng dẫn chạy ứng dụng

### 4.1 Yêu cầu tiên quyết
- **JDK 21** (OpenJDK 21 hoặc Oracle JDK 21)
- **Apache Maven 3.9+**
- **MySQL Server 8.0+** đang chạy trên cổng `3306`

### 4.2 Cấu hình kết nối MySQL (`.env`)
Tạo file `.env` trong thư mục `petshopsalepoint/` (không commit lên Git) với thông tin kết nối MySQL cục bộ:

```env
DB_URL=jdbc:mysql://localhost:3306/petshop_salespoint?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Ho_Chi_Minh
DB_USERNAME=root
DB_PASSWORD=YOUR_MYSQL_PASSWORD
```

> Database `petshop_salespoint` sẽ được tự động tạo nếu chưa tồn tại và Hibernate (`ddl-auto=update`) sẽ tự sinh toàn bộ bảng. Cấu trúc bảng thực tế được ghi chép đầy đủ trong [`petshopsalepoint/src/main/resources/db/schema.sql`](petshopsalepoint/src/main/resources/db/schema.sql).

### 4.3 Chạy ứng dụng với MySQL và dữ liệu mẫu (`demo`)

```powershell
cd petshopsalepoint
mvn spring-boot:run "-Dspring-boot.run.profiles=demo" "-Dspring-boot.run.arguments=--demo.password=123"
```

Truy cập `http://localhost:8080/login` và đăng nhập bằng một trong 3 tài khoản mẫu (mật khẩu là giá trị truyền ở `--demo.password`):
- **Quản lý (`ROLE_MANAGER`):** `manager`
- **Nhân viên (`ROLE_STAFF`):** `staff`, `staff2`

> **Chạy nhanh bằng H2 trong bộ nhớ (không cần MySQL):**
> ```powershell
> cd petshopsalepoint
> mvn spring-boot:run "-Dspring-boot.run.useTestClasspath=true" "-Dspring-boot.run.profiles=demo,localdemo" "-Dspring-boot.run.arguments=--demo.password=123"
> ```

### 4.4 Kiểm thử

Giỏ hàng và thanh toán dùng [bộ kịch bản thủ công](docs/tv2work/BO_KICH_BAN_KIEM_THU.md) gồm 20 ca, kèm [ảnh minh chứng](docs/tv2work/minh-chung/README.md).

Chạy các bộ kiểm thử tự động còn lại:

- **H2:** `mvn clean test` trong thư mục `petshopsalepoint`. Lượt xác minh ngày 28/12/2026 đạt 24/24 ca.
- **H2 và MySQL:** cấu hình MySQL theo mục 4.2 rồi chạy `mvn clean test "-Dtest=*Test,*MySqlIT"` trong cùng thư mục.

---

## 5. Tài liệu đồ án liên quan
- [Đặc tả yêu cầu phần mềm (SRS)](docs/SRS.md)
- [Hướng dẫn Phân tích, Thiết kế UML & Cài đặt](docs/ANALYSIS_AND_DESIGN_GUIDE.md)
- [Tài liệu tham khảo Salespoint Framework](https://st.inf.tu-dresden.de/SalesPoint/salespoint-reference.html)

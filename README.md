# Pet Shop Salespoint — Hệ thống Quản lý Bán hàng Cửa hàng Đồ dùng Thú cưng

Đồ án kết thúc học phần **Phát triển phần mềm hướng đối tượng (OOSE)** — **Đề tài số 11**: Xây dựng ứng dụng web quản lý bán hàng cho cửa hàng đồ dùng thú cưng (thức ăn, đồ chơi, phụ kiện) sử dụng **Salespoint Framework**.

---

## 1. Công nghệ sử dụng

| Thành phần | Công nghệ |
| :--- | :--- |
| **Ngôn ngữ** | Java 21 (LTS) |
| **Framework nền tảng** | Spring Boot 3.3.4, Salespoint Framework 10.0.0 |
| **Giao diện (UI)** | Thymeleaf + Thymeleaf Spring Security 6 Extras |
| **Cơ sở dữ liệu & ORM** | MySQL 8.x (MySQL Connector/J JDBC), Spring Data JPA & Hibernate ORM |
| **Bảo mật** | Spring Security + Salespoint `UserAccountManagement` (BCrypt) |
| **Quản lý build & Test** | Apache Maven, JUnit 5, Spring Boot Test |

---

## 2. Tính năng chính (Đề tài số 11)

- **Đăng nhập & Phân quyền (FR-01, FR-02):** Hai vai trò `ROLE_MANAGER` (Quản lý) và `ROLE_STAFF` (Nhân viên bán hàng), kiểm tra quyền ở phía máy chủ (`@PreAuthorize`).
- **Quản lý danh mục sản phẩm thú cưng (FR-03, FR-04):** Quản lý thức ăn, đồ chơi, phụ kiện với thuộc tính đặc thù (mã SKU, loại thú cưng, trọng lượng, hạn sử dụng, trạng thái ngừng kinh doanh — không xóa cứng làm mất lịch sử đơn hàng).
- **Quản lý tồn kho & Nhập hàng (FR-05, FR-06):** Theo dõi tồn kho bằng `UniqueInventory` của Salespoint và lưu lịch sử nhập kho (`StockReceipt`).
- **Bán hàng tại quầy & Giỏ hàng (FR-07 → FR-11):** Lập giỏ hàng (`Cart`), tính tổng tiền phía server, xác nhận thanh toán mô phỏng, kiểm tra tồn kho nghiêm ngặt trước khi chốt đơn và cập nhật tồn kho trong `@Transactional`.
- **Tra cứu lịch sử đơn hàng (FR-12):** Quản lý xem toàn bộ đơn hàng; nhân viên xem đơn hàng trong phạm vi được phép.
- **Mở rộng theo đề tài 11 (EX-04):** Lọc sản phẩm theo **loại thú cưng** (Chó, Mèo, Chim, Cá, Thú nhỏ) và **nhóm sản phẩm** (Thức ăn, Đồ chơi, Phụ kiện).

---

## 3. Cấu trúc thư mục dự án

```text
pet-store-salespoint/
├── README.md                              # Tài liệu tổng quan & hướng dẫn chạy
├── docs/
│   ├── SRS.md                             # Đặc tả yêu cầu phần mềm (Đề tài 11)
│   └── ANALYSIS_AND_DESIGN_GUIDE.md       # Hướng dẫn phân tích, UML, Design Pattern & kiểm thử
└── petshopsalepoint/                      # Mã nguồn Maven (Java 21 + Spring Boot + Salespoint)
    ├── pom.xml
    └── src/
        ├── main/
        │   ├── java/                      # Source code ứng dụng
        │   └── resources/
        │       ├── application.properties # Cấu hình MySQL, JPA/Hibernate, Thymeleaf
        │       ├── templates/             # Giao diện HTML Thymeleaf
        │       └── static/                # CSS, JS, hình ảnh tĩnh
        └── test/java/                     # Unit Test & Integration Test
```

---

## 4. Yêu cầu môi trường & Hướng dẫn cài đặt

### 4.1 Yêu cầu tiên quyết
- **JDK 21** (OpenJDK 21 hoặc Oracle JDK 21)
- **Apache Maven 3.9+** (hoặc sử dụng Maven tích hợp trong IntelliJ IDEA)
- **MySQL Server 8.0+** đang chạy trên cổng `3306`

### 4.2 Cấu hình cơ sở dữ liệu MySQL
Mở file `petshopsalepoint/src/main/resources/application.properties` và cập nhật tài khoản MySQL phù hợp với máy của bạn:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/petshop_salespoint?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Ho_Chi_Minh
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD
```

> Database `petshop_salespoint` sẽ tự động được tạo nếu chưa tồn tại (`createDatabaseIfNotExist=true`), và các bảng sẽ được Hibernate tự động sinh nhờ `spring.jpa.hibernate.ddl-auto=update`.

### 4.3 Chạy ứng dụng

```bash
cd petshopsalepoint
mvn clean spring-boot:run
```

Sau khi khởi động thành công, truy cập trình duyệt tại: `http://localhost:8080`

### 4.4 Chạy kiểm thử tự động

```bash
cd petshopsalepoint
mvn test
```

---

## 5. Tài khoản Demo (Dự kiến trong `DataInitializer`)

| Vai trò | Tên đăng nhập | Mật khẩu | Quyền hạn |
| :--- | :--- | :--- | :--- |
| Quản lý cửa hàng (`ROLE_MANAGER`) | `manager` | `123` | Quản lý sản phẩm, nhập kho, bán hàng, xem toàn bộ đơn hàng |
| Nhân viên bán hàng (`ROLE_STAFF`) | `staff` | `123` | Xem/lọc sản phẩm, xem tồn kho, lập giỏ hàng, bán hàng, xem đơn của mình |

---

## 6. Tài liệu đồ án liên quan
- [Đặc tả yêu cầu phần mềm (SRS)](docs/SRS.md)
- [Hướng dẫn Phân tích, Thiết kế UML & Cài đặt](docs/ANALYSIS_AND_DESIGN_GUIDE.md)
- [Tài liệu tham khảo Salespoint Framework](https://st.inf.tu-dresden.de/SalesPoint/salespoint-reference.html)

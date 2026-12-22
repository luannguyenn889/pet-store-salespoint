# Phân tích Dự án & Hệ thống Thiết kế UI/UX — Pet Shop Salespoint

> Tài liệu này được xây dựng dựa trên kết quả phân tích mã nguồn thực tế, tài liệu `docs/SRS.md`, `petshopsalepoint/src/main/resources/db/schema.sql`, và hướng dẫn từ skill **`ui-ux-pro-max`**.

---

## 1. Phân tích hiện trạng dự án

### 1.1 Tổng quan kỹ thuật
| Thành phần | Công nghệ / Phiên bản | Hiện trạng trong mã nguồn |
| :--- | :--- | :--- |
| **Ngôn ngữ** | Java 21 (LTS) | Đã cấu hình trong `petshopsalepoint/pom.xml` |
| **Framework** | Spring Boot `3.3.4`, Salespoint Framework `10.0.0` | Đã khai báo dependency & repository |
| **Giao diện** | Thymeleaf + `thymeleaf-extras-springsecurity6` | Hiện mới có trang khung `templates/index.html` và `static/css/style.css` cơ bản |
| **CSDL & ORM** | MySQL 8.x, Spring Data JPA / Hibernate 6 | Đã có tài liệu thiết kế schema chi tiết `src/main/resources/db/schema.sql` (chưa tạo Entity) |
| **Bảo mật** | Spring Security + Salespoint `UserAccountManagement` | Chưa cài đặt `SecurityConfig` và `@PreAuthorize` |
| **Kiểm thử** | JUnit 5, Spring Boot Test, H2 (test scope) | Chưa có file test |

### 1.2 Mô hình nghiệp vụ & Phân quyền (Đề tài 11)
- **Quản lý cửa hàng (`ROLE_MANAGER`):** Quản lý danh mục `PetProduct` (thêm, sửa, ngừng kinh doanh `active = false`, không xóa cứng), xem và nhập tồn kho (`UniqueInventoryItem` + lưu vết `StockReceipt`), xem toàn bộ đơn hàng.
- **Nhân viên bán hàng (`ROLE_STAFF`):** Xem/lọc sản phẩm theo loại thú cưng & nhóm hàng (`EX-04`), xem tồn kho, lập giỏ hàng & thanh toán mô phỏng (`CASH`, `BANK_TRANSFER`, `CARD`), xem đơn hàng do chính mình tạo (`BR-10`).
- **Quy tắc nghiệp vụ quan trọng tác động trực tiếp đến UI:**
  - `BR-01`: Số lượng trong giỏ và số lượng nhập kho phải là số nguyên dương (`> 0`).
  - `BR-02`: Ẩn/chặn thêm vào giỏ đối với sản phẩm ngừng kinh doanh (`active = false`).
  - `BR-03`: Cảnh báo và **chặn bán** thức ăn (`FOOD`) đã hết hạn sử dụng (`expiryDate < hôm nay`).
  - `BR-04` / `BR-08`: Tổng tiền tính lại phía máy chủ; hóa đơn lưu **snapshot tên & đơn giá** tại thời điểm bán.
  - `BR-05` / `BR-06`: Khi tồn kho không đủ, giữ nguyên giỏ hàng và báo rõ sản phẩm nào thiếu, còn lại bao nhiêu.
  - `BR-11`: Mã `SKU` duy nhất, `price > 0`, `weightGrams > 0` (nếu nhập).
  - `BR-12`: Mọi lần nhập kho phải lưu phiếu `StockReceipt`.

---

## 2. Hệ thống Thiết kế (Design System — `ui-ux-pro-max`)

### 2.1 Định hướng thẩm mỹ & Mật độ
- **Phong cách:** Sạch, thân thiện cửa hàng thú cưng nhưng tối ưu cho tốc độ quầy bán hàng (**PoS**).
- **Mật độ giao diện (Density):** `7/10` — cân bằng giữa khả năng quét nhanh bảng dữ liệu/giỏ hàng và độ thoáng mắt (nhịp khoảng cách `4px / 8px`).
- **Nguyên tắc màu sắc:** Giữ tinh thần màu Teal sẵn có trong `petshopsalepoint/src/main/resources/static/css/style.css`, chuẩn hóa thành bộ **Caring Teal + Warm Orange** theo bảng màu Veterinary/Pet Care của `ui-ux-pro-max` và nâng độ tương phản chữ trắng trên nút chính (`#0F766E` ≈ `5.4:1`, đạt chuẩn WCAG AA).

### 2.2 Color Tokens (`docs/design/assets/style.css`)
| Token CSS | Mã màu | Vai trò sử dụng |
| :--- | :--- | :--- |
| `--color-primary` | `#0F766E` | Nút hành động chính, menu active, tiêu điểm thương hiệu |
| `--color-primary-hover` | `#115E59` | Trạng thái hover nút chính |
| `--color-secondary` | `#14B8A6` | Điểm nhấn phụ, gradient logo/hero |
| `--color-accent` | `#EA580C` | Nút CTA khẩn cấp/chốt đơn (`Xác nhận thanh toán`), badge giỏ hàng |
| `--color-bg` | `#F4F7F6` | Nền toàn ứng dụng (nhẹ, không chói mắt) |
| `--color-surface` | `#FFFFFF` | Card, bảng, modal, topbar |
| `--color-border` | `#E2E8F0` | Viền card, đường phân cách bảng |
| `--color-text` | `#0F172A` | Văn bản chính |
| `--color-text-secondary` | `#475569` | Mô tả phụ, header bảng |
| `--color-success` / bg | `#15803D` / `#DCFCE7` | Đang bán, hoàn tất, tồn kho dồi dào |
| `--color-warning` / bg | `#B45309` / `#FEF3C7` | Sắp hết kho (1–5), sắp hết hạn (≤ 15 ngày) |
| `--color-danger` / bg | `#B91C1C` / `#FEE2E2` | Hết hàng (0), hết hạn (`BR-03`), lỗi validation |

### 2.3 Typography
- **Font chính (Hỗ trợ tiếng Việt chuẩn):** `Be Vietnam Pro` (400, 500, 600, 700), fallback `-apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif`.
- **Font mã & số liệu:** `JetBrains Mono` cho mã SKU/mã đơn (`FOOD-DOG-01`, `#DH-2612-018`) và `font-variant-numeric: tabular-nums` cho tất cả cột giá tiền VND, số lượng tồn kho.

### 2.4 Icons & Tương tác (A11y / UX Checklist)
- Dùng **SVG inline nét mảnh đồng nhất (2px stroke)** thay vì emoji làm icon điều hướng.
- Tất cả icon trang trí đặt cạnh văn bản đều có `aria-hidden="true"`; nút chỉ có icon có `aria-label`.
- Vòng viền focus rõ ràng (`:focus-visible`) hỗ trợ điều hướng bàn phím.
- Bộ lọc chip (`Loại thú cưng`, `Mức tồn kho`) dùng `flex-wrap` không cắt chữ khi thu nhỏ màn hình.
- Mọi bảng dữ liệu nằm trong `.table-responsive` (`overflow-x: auto`) để không tràn layout trên di động (`375px`, `768px`).
- Hỗ trợ `@media (prefers-reduced-motion: reduce)`.

---

## 3. Danh mục màn hình thiết kế mẫu (`docs/design/`)

### Hình ảnh Mockup (`docs/design/images/`)
| # | File Ảnh Mockup | Màn hình | Use Case / FR |
| :---: | :--- | :--- | :--- |
| 1 | `images/01-login.jpg` | Đăng nhập hệ thống | `UC-01`, `FR-01`, `FR-02` |
| 2 | `images/02-dashboard.jpg` | Trang chủ / Tổng quan | `FR-05`, `EX-01`, cảnh báo `BR-03` |
| 3 | `images/03-products.jpg` | Danh mục Sản phẩm & Bộ lọc | `UC-02`, `FR-03`, `FR-04`, `EX-04` |
| 4 | `images/04-pos-cart.jpg` | Bán hàng tại quầy & Giỏ hàng (PoS) | `UC-04`, `FR-07 → FR-11` |
| 5 | `images/05-inventory.jpg` | Tồn kho & Nhập hàng (`StockReceipt`) | `UC-03`, `FR-05`, `FR-06`, `BR-12` |
| 6 | `images/06-orders.jpg` | Lịch sử Đơn hàng & Chi tiết Hóa đơn | `UC-05`, `FR-12`, `BR-08`, `BR-10` |

### Prototype HTML tương tác
Mở trực tiếp file `docs/design/index.html` trên trình duyệt để xem mục lục và chuyển đổi giữa các màn hình:

| # | File Prototype | Tên màn hình | Vai trò chính | Use Case / FR / BR | Đường dẫn Thymeleaf dự kiến |
| :---: | :--- | :--- | :--- | :--- | :--- |
| 0 | `index.html` | Design Showcase Hub | Tất cả | Mục lục xem trước prototype | — |
| 1 | `01-login.html` | Đăng nhập hệ thống | Chung | `UC-01`, `FR-01`, `FR-02`, `NFR-02` | `GET /login` → `templates/auth/login.html` |
| 2 | `02-dashboard.html` | Trang chủ / Tổng quan | `MANAGER` / `STAFF` | `FR-05`, `EX-01`, cảnh báo `BR-03` | `GET /` → `templates/index.html` |
| 3 | `03-products.html` | Danh mục Sản phẩm & Bộ lọc | `MANAGER` / `STAFF` | `UC-02`, `FR-03`, `FR-04`, `EX-04`, `BR-08`, `BR-11` | `GET /products` → `templates/products/list.html` |
| 4 | `04-pos-cart.html` | Bán hàng tại quầy & Giỏ hàng (PoS) | `STAFF` | `UC-04`, `FR-07 → FR-11`, `BR-01 → BR-07` | `GET /cart` → `templates/cart/pos.html` |
| 5 | `05-inventory.html` | Tồn kho & Nhập hàng (`StockReceipt`) | `MANAGER` | `UC-03`, `FR-05`, `FR-06`, `EX-01`, `BR-01`, `BR-12` | `GET /inventory` → `templates/inventory/list.html` |
| 6 | `06-orders.html` | Lịch sử Đơn hàng & Hóa đơn chi tiết | `MANAGER` / `STAFF` | `UC-05`, `FR-12`, `BR-08`, `BR-10` | `GET /orders` → `templates/orders/list.html` |

---

## 4. Gợi ý chuyển đổi sang Spring Boot + Thymeleaf
1. Copy `docs/design/assets/style.css` → `petshopsalepoint/src/main/resources/static/css/style.css` (hoặc giữ làm stylesheet chính).
2. Tách phần sidebar + topbar dùng chung thành **Thymeleaf Fragment** (`templates/fragments/layout.html`), gắn `sec:authorize="hasRole('MANAGER')"` và `sec:authorize="hasRole('STAFF')"` để ẩn/hiện menu theo vai trò (vẫn bắt buộc giữ `@PreAuthorize` phía server).
3. Chuyển các bảng dữ liệu động sang `th:each`, form nhập liệu sang `th:object` + `th:field` + `th:errors` kèm CSRF token của Spring Security.
4. Giữ `docs/design/` trong repo để làm tài liệu báo cáo đồ án (chụp ảnh giao diện/minh chứng đối chiếu với code thực tế).

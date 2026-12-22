# TÀI LIỆU DESIGN PATTERNS & TÁI SỬ DỤNG SALESPOINT FRAMEWORK
## Đề tài 11: Quản lý Cửa hàng Đồ dùng Thú cưng (`petshopsalepoint`)

Tài liệu này phục vụ trực tiếp cho **Chương 4.5 (Áp dụng mẫu thiết kế)** và **Chương 5 (Tích hợp và sử dụng Salespoint Framework)** trong Báo cáo đồ án, chỉ rõ:
1. **Những lớp/thành phần nào tái sử dụng trực tiếp từ Salespoint Framework 10.0.0** và phần nào nhóm phải tự viết.
2. **Các Design Pattern áp dụng**, dùng ở đâu, dùng như thế nào (kèm code mẫu) và lý do chọn thay vì cách đơn giản hơn.

---

## PHẦN 1. TÁI SỬ DỤNG TỪ SALESPOINT FRAMEWORK (20/100 ĐIỂM)

Nguyên tắc chấm điểm của đề bài: **không tự viết lại** những chức năng nền tảng mà Salespoint đã cung cấp (`Catalog`, `Inventory`, `Orders`, `User Accounts`), đồng thời phải chỉ rõ **ranh giới giữa Framework và code của nhóm**.

### 1.1 Bảng tổng hợp tái sử dụng theo 4 mô-đun chính

| Mô-đun Salespoint | Lớp / Interface tái sử dụng | Chức năng có sẵn từ Salespoint | Phần nhóm mở rộng / tự xây dựng | Lý do |
| :--- | :--- | :--- | :--- | :--- |
| **Catalog**<br>`org.salespointframework.catalog` | • `Product`<br>• `Catalog<T>`<br>• `ProductIdentifier`<br>• `Metric` | • ID định danh `ProductIdentifier`, tên (`name`), giá (`MonetaryAmount`), đơn vị (`Metric`).<br>• CRUD & tìm kiếm cơ bản qua `Catalog<T>`. | • `PetProduct extends Product`<br>• `PetProductCatalog extends Catalog<PetProduct>`<br>• `CatalogService`, `CatalogController` | `Product` mặc định không có `sku`, `petType`, `productCategory`, `weightGrams`, `expiryDate` và cờ ngừng kinh doanh `active`. |
| **Inventory**<br>`org.salespointframework.inventory` | • `UniqueInventory<UniqueInventoryItem>`<br>• `UniqueInventoryItem`<br>• `Quantity` | • Quản lý mỗi sản phẩm 1 bản ghi tồn kho.<br>• Cộng/trừ tồn kho (`increaseQuantity`, `decreaseQuantity`).<br>• Tự động trừ kho khi `OrderManagement.completeOrder()` chạy. | • `StockReceipt` + `StockReceiptRepository`<br>• `InventoryService` (`validateStockForCart`, `restock`)<br>• `InsufficientStockException` | `UniqueInventory` chỉ lưu *tồn kho hiện tại*, không lưu lịch sử từng lần nhập (`FR-06`, `BR-12`) và chưa kiểm tra đồng loạt cả giỏ kèm thông báo chi tiết sản phẩm thiếu (`BR-06`). |
| **Orders & Payment**<br>`org.salespointframework.order`<br>`org.salespointframework.payment` | • `Cart`, `CartItem`<br>• `Order`, `OrderLine`<br>• `OrderManagement<Order>`<br>• `OrderStatus`<br>• `Cash.CASH`, `PaymentMethod` | • Quản lý giỏ hàng, tự tính `Cart.getTotal()` ở server (`BR-04`).<br>• `OrderLine` tự động **snapshot tên & đơn giá tại thời điểm bán** (`BR-08`).<br>• `OrderManagement.findBy(UserAccount)` lọc đơn theo nhân viên (`BR-10`). | • `CheckoutService` (`@Transactional`)<br>• `PaymentStrategy` + `Cash/BankTransfer/CardPaymentStrategy`<br>• `CartController`, `OrderController` | Salespoint không tự chặn sản phẩm ngừng bán (`active=false`) hoặc thức ăn hết hạn (`expiryDate`), và cần gom luồng kiểm tra tồn kho + thanh toán + hoàn tất đơn vào 1 transaction (`BR-07`). |
| **User Accounts**<br>`org.salespointframework.useraccount` | • `UserAccount`<br>• `UserAccountManagement`<br>• `Role`<br>• `Password.UnencryptedPassword`<br>• `@LoggedIn` | • Tạo/tìm tài khoản, phân quyền `Role`.<br>• Tự động mã hóa mật khẩu bằng **BCrypt** (`NFR-02`).<br>• `@LoggedIn` lấy `UserAccount` đang đăng nhập ở Controller. | • `SecurityConfig` (`SecurityFilterChain`, `@EnableMethodSecurity`)<br>• Gắn `@PreAuthorize` ở Controller/Service | Salespoint quản lý dữ liệu user, còn luật phân quyền URL/Method (`ROLE_MANAGER` vs `ROLE_STAFF`) phải do nhóm cấu hình phía server (`NFR-03`). |
| **Core**<br>`org.salespointframework.core` | • `DataInitializer` | • Hook tự động chạy khi ứng dụng khởi động để nạp dữ liệu mẫu. | • `PetShopDataInitializer implements DataInitializer` | Khởi tạo sẵn tài khoản `manager`, `staff` và 8–12 sản phẩm đồ dùng thú cưng kèm tồn kho để demo. |

### 1.2 Những thành phần Salespoint KHÔNG sử dụng (có chủ đích)
- **`Accountancy` (`org.salespointframework.accountancy`):** Đề tài không yêu cầu nghiệp vụ kế toán đầy đủ (Mục 17 đề bài).
- **`BusinessTime` (`org.salespointframework.time`):** Không cần giả lập trôi thời gian kinh doanh; dùng trực tiếp `LocalDate.now()` (kiểm tra hạn sử dụng) và `Order.getDateCreated()` là đủ và dễ kiểm thử.

---

## PHẦN 2. CÁC DESIGN PATTERN ÁP DỤNG TRONG BÀI TOÁN

### Pattern 1: Facade Pattern — `CheckoutService` *(Bắt buộc trong MVP)*

* **Vấn đề cần giải quyết:** Luồng xác nhận bán hàng (`UC-04`, `FR-09 → FR-11`) phải phối hợp nhiều thành phần rời rạc: kiểm tra giỏ rỗng, kiểm tra từng sản phẩm còn `active` và chưa hết hạn (`expiryDate`), gọi `InventoryService` kiểm tra tồn kho, lấy `PaymentMethod` từ `PaymentStrategy`, tạo `Order`, chuyển `CartItem` sang `OrderLine`, gọi `OrderManagement.payOrder()` & `completeOrder()` (trừ kho) và dọn `Cart`.
* **Lý do chọn (thay vì viết thẳng ở Controller):**
  * Nếu viết hết trong `CartController`, Controller sẽ bị phình to, vi phạm tách tầng (`NFR-05`).
  * Khó quản lý `@Transactional` đồng bộ để rollback toàn bộ khi có lỗi giữa chừng (`BR-07`).
  * Đóng gói sau một hàm `CheckoutService.checkout(...)` giúp dễ viết Unit/Integration Test không cần HTTP layer.
* **Vị trí áp dụng:** `CheckoutService.checkout(Cart, UserAccount, PaymentType)` (được gọi bởi `CartController`).
* **Các lớp tham gia:**
  * *Facade:* `CheckoutService`
  * *Subsystems:* `InventoryService`, `OrderManagement<Order>`, `PaymentStrategy`, `Cart`
  * *Client:* `CartController`

```java
@Service
@Transactional
public class CheckoutService {

    private final InventoryService inventoryService;
    private final OrderManagement<Order> orderManagement;
    private final List<PaymentStrategy> paymentStrategies;

    public CheckoutService(InventoryService inventoryService,
                           OrderManagement<Order> orderManagement,
                           List<PaymentStrategy> paymentStrategies) {
        this.inventoryService = inventoryService;
        this.orderManagement = orderManagement;
        this.paymentStrategies = paymentStrategies;
    }

    public Order checkout(Cart cart, UserAccount staff, PaymentType paymentType) {
        if (cart.isEmpty()) {
            throw new IllegalStateException("Giỏ hàng đang trống.");
        }

        // 1. Kiểm tra trạng thái kinh doanh & hạn sử dụng (BR-02, BR-03)
        LocalDate today = LocalDate.now();
        for (CartItem item : cart) {
            if (item.getProduct() instanceof PetProduct petProduct) {
                if (!petProduct.isActive()) {
                    throw new IllegalStateException("Sản phẩm đã ngừng kinh doanh: " + petProduct.getName());
                }
                if (petProduct.isExpired(today)) {
                    throw new IllegalStateException("Sản phẩm đã hết hạn sử dụng: " + petProduct.getName());
                }
            }
        }

        // 2. Kiểm tra tồn kho toàn bộ giỏ hàng trước khi chốt (BR-05, BR-06)
        inventoryService.validateStockForCart(cart);

        // 3. Chọn PaymentStrategy tạo PaymentMethod
        PaymentMethod method = paymentStrategies.stream()
                .filter(s -> s.supports(paymentType))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Phương thức thanh toán không hợp lệ"))
                .createPaymentMethod();

        // 4. Tạo đơn, thanh toán và hoàn tất (Salespoint tự snapshot OrderLine & trừ kho trong transaction)
        Order order = new Order(staff, method);
        cart.addItemsTo(order);
        orderManagement.save(order);
        orderManagement.payOrder(order);
        orderManagement.completeOrder(order);

        cart.clear();
        return order;
    }
}
```

---

### Pattern 2: Strategy Pattern — `PaymentStrategy` *(Bắt buộc trong MVP)*

* **Vấn đề cần giải quyết:** Hệ thống hỗ trợ 3 phương thức thanh toán mô phỏng theo Giả định #7 (`CASH` — Tiền mặt, `BANK_TRANSFER` — Chuyển khoản, `CARD` — Thẻ), mỗi loại có cách tạo `PaymentMethod` (hoặc mô tả/kiểm tra) khác nhau và có thể mở rộng thêm Ví điện tử sau này.
* **Lý do chọn (thay vì dùng `switch-case` / `if-else` trong `CheckoutService`):**
  * Tuân thủ nguyên lý **Open/Closed (OCP)**: khi thêm phương thức thanh toán mới (ví dụ `MOMO`), chỉ cần tạo thêm 1 class `@Component implements PaymentStrategy`, không cần sửa code trong `CheckoutService`.
  * Dễ kết hợp với Dependency Injection của Spring (`List<PaymentStrategy>`).
* **Vị trí áp dụng:** Package `order` (hoặc `service` + `dto` nếu chia theo tầng), được inject vào `CheckoutService`.
* **Các lớp tham gia:**
  * *Strategy Interface:* `PaymentStrategy`
  * *Concrete Strategies:* `CashPaymentStrategy`, `BankTransferPaymentStrategy`, `CardPaymentStrategy`
  * *Context:* `CheckoutService`

```java
public interface PaymentStrategy {
    boolean supports(PaymentType type);
    PaymentMethod createPaymentMethod();
}

@Component
public class CashPaymentStrategy implements PaymentStrategy {
    @Override
    public boolean supports(PaymentType type) {
        return type == PaymentType.CASH;
    }

    @Override
    public PaymentMethod createPaymentMethod() {
        return Cash.CASH; // Tái sử dụng trực tiếp Cash của Salespoint
    }
}

@Component
public class BankTransferPaymentStrategy implements PaymentStrategy {
    @Override
    public boolean supports(PaymentType type) {
        return type == PaymentType.BANK_TRANSFER;
    }

    @Override
    public PaymentMethod createPaymentMethod() {
        return new PaymentMethod("Chuyển khoản ngân hàng (Mô phỏng)");
    }
}
```

> *(Mở rộng tùy chọn `EX-05`: Nếu nhóm làm thêm chức năng giảm giá theo quy tắc, có thể áp dụng y hệt Strategy Pattern với interface `DiscountStrategy` mà không sửa `Catalog` hay `Inventory`.)*

---

### Pattern 3: Specification Pattern — `PetProductSpecification` *(Khuyên dùng cho mở rộng `EX-04` & `EX-01`)*

* **Vấn đề cần giải quyết:** Trang danh mục/bán hàng cần lọc sản phẩm kết hợp nhiều tiêu chí động cùng lúc: *từ khóa (tên/SKU)* + *loại thú cưng (`petType`)* + *nhóm hàng (`productCategory`)* + *trạng thái (`active = true` cho nhân viên)*.
* **Lý do chọn (thay vì viết nhiều hàm query tổ hợp trong Repository):**
  * Nếu viết tay mọi tổ hợp `findByPetTypeAndCategoryAndActive...` sẽ sinh ra rất nhiều method trùng lặp và `if/else` rối rắm.
  * `Specification<PetProduct>` (có sẵn qua `JpaSpecificationExecutor<PetProduct>`) đóng gói từng tiêu chí lọc thành hàm nhỏ độc lập và ghép lại bằng `.and(...)`.
* **Vị trí áp dụng:** `PetProductCatalog extends Catalog<PetProduct>, JpaSpecificationExecutor<PetProduct>` và `PetProductSpecification` được gọi trong `CatalogService`.

```java
public class PetProductSpecification {

    public static Specification<PetProduct> hasActive(Boolean active) {
        return (root, query, cb) -> active == null ? null : cb.equal(root.get("active"), active);
    }

    public static Specification<PetProduct> hasPetType(PetType petType) {
        return (root, query, cb) -> petType == null ? null : cb.equal(root.get("petType"), petType);
    }

    public static Specification<PetProduct> hasCategory(ProductCategory category) {
        return (root, query, cb) -> category == null ? null : cb.equal(root.get("productCategory"), category);
    }

    public static Specification<PetProduct> matchesKeyword(String keyword) {
        return (root, query, cb) -> {
            if (keyword == null || keyword.isBlank()) return null;
            String pattern = "%" + keyword.trim().toLowerCase() + "%";
            return cb.or(
                cb.like(cb.lower(root.get("name")), pattern),
                cb.like(cb.lower(root.get("sku")), pattern)
            );
        };
    }
}
```

---

### Pattern 4: Observer / Event-Driven Pattern (`@EventListener`) *(Tùy chọn cho `EX-08` hoặc cảnh báo tồn kho)*

* **Vấn đề cần giải quyết:** Khi đơn hàng hoàn tất (`OrderCompleted`), nếu cần ghi nhận lịch sử thao tác (`EX-08`) hoặc kiểm tra cảnh báo sản phẩm sắp hết hàng (`<= 5`), việc nhét thẳng vào `CheckoutService` sẽ làm tăng phụ thuộc chéo.
* **Cách dùng:** Salespoint/Spring Modulith phát sự kiện khi đơn hàng hoàn tất (`OrderEvents.OrderCompleted`). Nhóm chỉ cần tạo một `@Component` lắng nghe bằng `@EventListener` hoặc `@ApplicationModuleListener` để xử lý tách biệt.
* **Khuyến nghị:** Chỉ dùng nếu nhóm triển khai `EX-08`; bản MVP không bắt buộc.

---

## PHẦN 3. CÁC PATTERN KHÔNG TỰ VIẾT LẠI (ĐỂ TRÁNH MẤT ĐIỂM KHI VẤN ĐÁP)

Theo mục 8.4 đề bài (*"Không yêu cầu cài đặt lại những cơ chế mà Salespoint hoặc Spring đã cung cấp"*), nhóm **không tự viết lại** các mẫu sau, nhưng có thể giải thích khi giảng viên hỏi về kiến trúc:

| Pattern | Framework đã đảm nhiệm | Minh chứng trong dự án |
| :--- | :--- | :--- |
| **Singleton** | Spring IoC Container | Mọi `@Service`, `@Repository`, `@Controller`, `@Component` mặc định chỉ có 1 instance. |
| **Proxy / Decorator** | Spring AOP | `@Transactional` trên `CheckoutService`/`InventoryService` và `@PreAuthorize` được Spring bọc qua Proxy tự động. |
| **Repository / DAO** | Spring Data JPA & Salespoint | `PetProductCatalog`, `UniqueInventory`, `StockReceiptRepository` đều là interface do Spring sinh proxy cài đặt. |
| **MVC / Front Controller** | Spring MVC & Thymeleaf | `DispatcherServlet` điều phối request tới `@Controller` và render view `.html`. |

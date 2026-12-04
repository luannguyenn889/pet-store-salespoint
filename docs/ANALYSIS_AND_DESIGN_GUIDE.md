# HƯỚNG DẪN CÁCH LÀM PHÂN TÍCH & THIẾT KẾ HƯỚNG ĐỐI TƯỢNG
## Đề tài 11: Quản lý Cửa hàng Đồ dùng Thú cưng (Salespoint Framework)

Tài liệu này hướng dẫn chi tiết từng bước thực hiện phân tích, mô hình hóa UML, thiết kế lớp tích hợp Salespoint Framework, áp dụng mẫu thiết kế, kiểm thử và bảo vệ đồ án — bám sát cấu trúc chấm điểm (Thiết kế & UML 25đ, Salespoint 20đ, Cài đặt & Kiểm thử 20đ).

---

## 1. Lộ trình thực hiện chuẩn (Tránh các lỗi mất điểm phổ biến)

1. **Bước 1 — Chốt SRS & Phạm vi MVP:** Hoàn thiện `FR-01` đến `FR-12` trước. Chỉ làm `EX-04` (lọc theo loại thú cưng) sau khi luồng bán hàng chính đã chạy ổn và có test pass.
2. **Bước 2 — Phân tích miền nghiệp vụ (Analysis Model):** Vẽ *Analysis Class Diagram* chỉ gồm các khái niệm nghiệp vụ (`PetProduct`, `InventoryItem`, `StockReceipt`, `Cart`, `Order`, `OrderLine`, `UserAccount`), **chưa đưa** `Controller`, `Repository`, hay `DTO` vào sơ đồ này.
3. **Bước 3 — Thiết kế tích hợp Salespoint & Design Class Diagram:** Xác định rõ lớp nào kế thừa từ Salespoint, lớp nào gọi dịch vụ Salespoint qua Dependency Injection, và lớp nào nhóm tự tạo mới.
4. **Bước 4 — Vẽ 2 Sequence Diagram cốt lõi:**
   - Luồng bán hàng (từ khi xác nhận giỏ hàng → kiểm tra tồn kho → tạo đơn → trừ kho → trả kết quả).
   - Luồng quản lý (nhập hàng → kiểm tra quyền → cộng tồn kho → lưu `StockReceipt`).
5. **Bước 5 — Cài đặt MVP + Viết Test song song:** Cài đặt bám sát Design Class Diagram. Khi chỉnh sửa code, **phải cập nhật lại UML** để đảm bảo sơ đồ khớp 100% với mã nguồn khi bảo vệ.

---

## 2. Phân định rõ: Salespoint Framework vs. Nhóm tự phát triển

Đây là phần chấm **20/100 điểm**. Nhóm tuyệt đối **không tự viết lại** giỏ hàng, đơn hàng hay tồn kho từ đầu.

| Nghiệp vụ | Thành phần Salespoint sử dụng | Cách nhóm mở rộng / tự xây dựng | Lý do |
| :--- | :--- | :--- | :--- |
| **Danh mục sản phẩm** | `Product`, `Catalog<T>` | Tạo entity `PetProduct extends Product` (thêm `sku`, `category`, `petType`, `weightGrams`, `expiryDate`, `active`) và `PetProductCatalog extends Catalog<PetProduct>`. | `Product` của Salespoint chỉ có `id`, `name`, `price`, `categories`. Cần kế thừa để bổ sung thuộc tính đặc thù đề tài 11 và cờ ngừng kinh doanh `active`. |
| **Tồn kho** | `UniqueInventory<UniqueInventoryItem>`, `UniqueInventoryItem`, `Quantity` | Tạo `InventoryService` để kiểm tra tồn kho và nhập hàng; tự tạo entity `StockReceipt` + `StockReceiptRepository` để lưu lịch sử nhập kho. | `UniqueInventory` chỉ lưu số lượng tồn hiện tại, không lưu lịch sử từng phiếu nhập theo yêu cầu `FR-06`. |
| **Giỏ hàng & Đơn hàng** | `Cart`, `CartItem`, `Order`, `OrderLine`, `OrderManagement<Order>`, `PaymentMethod` | Tạo `CheckoutService` (Facade + `@Transactional`) điều phối kiểm tra sản phẩm ngừng bán, kiểm tra tồn kho, tạo đơn, thanh toán mô phỏng và trừ kho. | Đảm bảo kiểm tra tồn kho toàn bộ giỏ hàng trước khi hoàn tất và rollback an toàn nếu có lỗi (`BR-05`, `BR-06`). |
| **Tài khoản & Phân quyền** | `UserAccount`, `UserAccountManagement`, `Role`, `Password.UnencryptedPassword` | Tạo `SecurityConfig` (`SecurityFilterChain`, `@EnableMethodSecurity`) và `DataInitializer` nạp sẵn tài khoản `manager` (`ROLE_MANAGER`), `staff` (`ROLE_STAFF`). | Salespoint quản lý user & mã hóa mật khẩu; nhóm cấu hình luật phân quyền URL/Method phía server (`NFR-03`). |

---

## 3. Mô hình phân tích (Analysis Class Diagram)

Sơ đồ phân tích chỉ mô tả các khái niệm nghiệp vụ cốt lõi và mối quan hệ giữa chúng:

```mermaid
classDiagram
    class UserAccount {
        username
        role
    }
    class PetProduct {
        sku
        name
        price
        category
        petType
        weightGrams
        expiryDate
        active
    }
    class InventoryItem {
        quantity
    }
    class StockReceipt {
        quantityAdded
        createdAt
        note
    }
    class Cart {
        total
    }
    class CartItem {
        quantity
        price
    }
    class Order {
        dateCreated
        status
        paymentMethod
        total
    }
    class OrderLine {
        productName
        unitPrice
        quantity
    }

    PetProduct "1" -- "1" InventoryItem : tracked by
    PetProduct "1" -- "0..*" StockReceipt : restocked via
    UserAccount "1" -- "0..*" StockReceipt : recorded by
    Cart "1" *-- "0..*" CartItem : contains
    CartItem "0..*" --> "1" PetProduct : refers to
    UserAccount "1" -- "0..*" Order : creates
    Order "1" *-- "1..*" OrderLine : contains
    OrderLine "0..*" --> "1" PetProduct : snapshot of
```

---

## 4. Mô hình thiết kế (Design Class Diagram)

Thể hiện rõ lớp của **Salespoint** (`<<Salespoint>>`) và lớp do **nhóm thiết kế**:

```mermaid
classDiagram
    class Product {
        <<Salespoint>>
        +getId() ProductIdentifier
        +getName() String
        +getPrice() MonetaryAmount
    }
    class Catalog~T~ {
        <<Salespoint>>
        +findAll() Streamable~T~
        +findByName(String) Streamable~T~
    }
    class UniqueInventory~T~ {
        <<Salespoint>>
        +findByProduct(Product) Optional~T~
    }
    class OrderManagement~T~ {
        <<Salespoint>>
        +save(T) T
        +payOrder(T) boolean
        +completeOrder(T) void
        +findBy(UserAccount) Streamable~T~
    }

    class PetProduct {
        -String sku
        -ProductCategory category
        -PetType petType
        -Integer weightGrams
        -LocalDate expiryDate
        -boolean active
        +isExpired(LocalDate today) boolean
        +discontinue() void
    }
    class PetProductCatalog {
        <<interface>>
        +findByActiveTrue() List~PetProduct~
        +findByPetTypeAndActiveTrue(PetType) List~PetProduct~
        +findBySkuContainingIgnoreCaseOrNameContainingIgnoreCase(String, String) List~PetProduct~
    }
    class StockReceipt {
        -Long id
        -ProductIdentifier productId
        -String productName
        -int quantityAdded
        -String performedBy
        -LocalDateTime createdAt
        -String note
    }
    class InventoryService {
        +getAvailableQuantity(PetProduct) Quantity
        +restock(ProductIdentifier, int, String, UserAccount) StockReceipt
        +validateStockForCart(Cart) void
    }
    class CheckoutService {
        +checkout(Cart, UserAccount, PaymentType) Order
    }
    class PaymentStrategy {
        <<interface>>
        +supports(PaymentType) boolean
        +createPaymentMethod() PaymentMethod
    }
    class CashPaymentStrategy
    class BankTransferPaymentStrategy

    Product <|-- PetProduct
    Catalog <|-- PetProductCatalog
    PetProductCatalog ..> PetProduct : manages
    InventoryService --> UniqueInventory : uses
    InventoryService --> StockReceipt : creates
    CheckoutService --> InventoryService : validates stock
    CheckoutService --> OrderManagement : creates & completes order
    CheckoutService --> PaymentStrategy : selects payment
    PaymentStrategy <|.. CashPaymentStrategy
    PaymentStrategy <|.. BankTransferPaymentStrategy
```

---

## 5. Hai sơ đồ tuần tự (Sequence Diagrams) bắt buộc

### 5.1 Luồng bán hàng chính (`FR-09`, `FR-10`, `FR-11`)

```mermaid
sequenceDiagram
    actor Staff as Nhân viên (STAFF)
    participant UI as CartController (Thymeleaf)
    participant CS as CheckoutService (@Transactional)
    participant IS as InventoryService
    participant Inv as UniqueInventory (Salespoint)
    participant OM as OrderManagement (Salespoint)

    Staff->>UI: POST /cart/checkout (paymentType)
    UI->>CS: checkout(cart, userAccount, paymentType)
    CS->>CS: Kiểm tra giỏ không rỗng & mọi SP còn active, chưa hết hạn
    CS->>IS: validateStockForCart(cart)
    loop Từng CartItem trong Cart
        IS->>Inv: findByProduct(product)
        Inv-->>IS: UniqueInventoryItem (availableQty)
    end
    alt Không đủ tồn kho (requested > available)
        IS-->>CS: ném InsufficientStockException
        CS-->>UI: Exception (Rollback, không tạo đơn, không trừ kho)
        UI-->>Staff: Hiển thị thông báo lỗi thiếu tồn kho
    else Đủ tồn kho cho tất cả sản phẩm
        IS-->>CS: OK
        CS->>OM: Tạo Order, addItemsTo(order) từ Cart
        CS->>OM: payOrder(order)
        CS->>OM: completeOrder(order)
        Note over OM,Inv: Salespoint trừ tồn kho tương ứng trong cùng Transaction
        OM-->>CS: Order (COMPLETED)
        CS->>CS: cart.clear()
        CS-->>UI: Order đã lưu
        UI-->>Staff: Redirect tới trang chi tiết hóa đơn
    end
```

### 5.2 Luồng quản lý: Nhập thêm hàng (`FR-06`)

```mermaid
sequenceDiagram
    actor Manager as Quản lý (MANAGER)
    participant Sec as Spring Security (@PreAuthorize)
    participant Ctrl as InventoryController
    participant IS as InventoryService (@Transactional)
    participant Inv as UniqueInventory (Salespoint)
    participant Repo as StockReceiptRepository

    Manager->>Sec: POST /inventory/restock (productId, qty, note)
    alt Không phải ROLE_MANAGER
        Sec-->>Manager: 403 Forbidden
    else Hợp lệ ROLE_MANAGER
        Sec->>Ctrl: Cho phép thực thi
        Ctrl->>IS: restock(productId, qty, note, managerAccount)
        IS->>IS: Kiểm tra qty > 0
        IS->>Inv: findByProductIdentifier(productId)
        Inv-->>IS: UniqueInventoryItem
        IS->>Inv: save(item.increaseQuantity(Quantity.of(qty)))
        IS->>Repo: save(new StockReceipt(...))
        Repo-->>IS: StockReceipt đã lưu
        IS-->>Ctrl: StockReceipt
        Ctrl-->>Manager: Redirect /inventory + thông báo thành công
    end
```

---

## 6. Kiến trúc hệ thống & Tổ chức Package

### 6.1 Sơ đồ kiến trúc phân tầng

```mermaid
flowchart TB
    Browser[Trình duyệt Web]
    subgraph App["Ứng dụng Spring Boot + Salespoint (Java 21)"]
        View["Presentation Layer\nThymeleaf Templates + Spring MVC Controllers\nSpring Security (@PreAuthorize)"]
        Service["Business / Service Layer\nCatalogService, InventoryService, CheckoutService, OrderQueryService"]
        SP["Salespoint Framework Core\nCatalog, UniqueInventory, Cart, OrderManagement, UserAccountManagement"]
        Repo["Data Access Layer\nSpring Data JPA + Hibernate ORM"]
    end
    DB[(MySQL Database\nJDBC Driver)]

    Browser <--> View
    View --> Service
    Service --> SP
    Service --> Repo
    SP --> Repo
    Repo <--> DB
```

### 6.2 Cấu trúc package đề xuất (trong `src/main/java/org/example/petshop/`)

```text
org.example.petshop
├── PetShopApplication.java          (@EnableSalespoint)
├── config/
│   ├── SecurityConfig.java          (Phân quyền ROLE_MANAGER, ROLE_STAFF)
│   └── DataInitializer.java         (Nạp tài khoản mẫu & 10+ sản phẩm thú cưng)
├── catalog/
│   ├── PetProduct.java              (extends Salespoint Product)
│   ├── ProductCategory.java         (Enum: FOOD, TOY, ACCESSORY)
│   ├── PetType.java                 (Enum: DOG, CAT, BIRD, FISH, SMALL_PET, ALL)
│   ├── PetProductCatalog.java       (extends Salespoint Catalog<PetProduct>)
│   ├── ProductForm.java             (DTO + Bean Validation)
│   ├── CatalogService.java
│   └── CatalogController.java
├── inventory/
│   ├── StockReceipt.java            (Entity lưu lịch sử nhập kho)
│   ├── StockReceiptRepository.java
│   ├── InsufficientStockException.java
│   ├── InventoryService.java
│   └── InventoryController.java
└── order/
    ├── PaymentType.java             (Enum: CASH, BANK_TRANSFER)
    ├── PaymentStrategy.java         (Strategy Pattern)
    ├── CashPaymentStrategy.java
    ├── BankTransferPaymentStrategy.java
    ├── CheckoutService.java         (Facade Pattern + @Transactional)
    ├── CartController.java
    └── OrderController.java
```

---

## 7. Mẫu thiết kế (Design Patterns) áp dụng — Chuẩn bị trả lời vấn đáp

Đề bài yêu cầu chọn ít nhất 1 mẫu thiết kế có lý do thực tế, không gượng ép. Nhóm nên áp dụng 2 mẫu rõ ràng sau:

### Mẫu 1: Facade Pattern (`CheckoutService`)
- **Vấn đề:** Luồng xác nhận bán hàng phải phối hợp nhiều thành phần rời rạc (`Cart`, `PetProductCatalog`, `UniqueInventory`, `OrderManagement`, `PaymentStrategy`) và phải đảm bảo kiểm tra tồn kho + hoàn tất đơn trong cùng một transaction.
- **Lý do chọn:** Gói toàn bộ quy trình phức tạp vào một điểm vào duy nhất `CheckoutService.checkout(...)`, giúp `CartController` mỏng, dễ đọc và dễ viết Unit/Integration Test.
- **Các lớp tham gia:** `CheckoutService` (Facade), `InventoryService`, `OrderManagement`, `PaymentStrategy`, `CartController` (Client).
- **Tại sao không làm đơn giản hơn (viết trực tiếp trong Controller)?** Nếu đặt logic ở Controller sẽ vi phạm nguyên lý tách tầng (`NFR-05`), khó quản lý `@Transactional` rollback đồng bộ và khó tái sử dụng hoặc test độc lập không cần HTTP layer.

### Mẫu 2: Strategy Pattern (`PaymentStrategy`)
- **Vấn đề:** Hệ thống hỗ trợ nhiều phương thức thanh toán mô phỏng (Tiền mặt, Chuyển khoản ngân hàng, sau này có thể thêm Ví điện tử) với cách khởi tạo `PaymentMethod` và quy tắc kiểm tra khác nhau.
- **Lý do chọn:** Tách mỗi phương thức thanh toán thành một lớp chiến lược độc lập tuân theo nguyên lý **Open/Closed (OCP)** — thêm phương thức mới chỉ cần tạo thêm lớp implement `PaymentStrategy` mà không sửa `CheckoutService`.
- **Các lớp tham gia:** `PaymentStrategy` (Interface), `CashPaymentStrategy`, `BankTransferPaymentStrategy`, `CheckoutService` (Context).

---

## 8. Kế hoạch kiểm thử bắt buộc (Mục 10.2 đề bài)

| Mã Test | Kịch bản kiểm thử | Kết quả mong đợi |
| :--- | :--- | :--- |
| **TC-01** | Thêm 2 sản phẩm vào `Cart` với số lượng khác nhau | `Cart.getTotal()` bằng đúng tổng `đơn giá × số lượng`. |
| **TC-02** | Thêm sản phẩm với số lượng `0` hoặc `-2` | Bị từ chối, không thêm vào giỏ, có thông báo lỗi. |
| **TC-03** | Thêm sản phẩm đã ngừng kinh doanh (`active = false`) | Bị từ chối (`IllegalStateException` / lỗi nghiệp vụ). |
| **TC-04** | Thanh toán khi số lượng mua > tồn kho hiện tại | Ném `InsufficientStockException`, không tạo `Order`, tồn kho giữ nguyên. |
| **TC-05** | Thanh toán hợp lệ khi tồn kho đủ | Tạo `Order` trạng thái `COMPLETED`, tồn kho giảm đúng bằng số lượng bán. |
| **TC-06** | Giả lập lỗi giữa chừng trong transaction thanh toán | Transaction rollback, tồn kho không bị giảm. |
| **TC-07** | Tài khoản `STAFF` gửi request POST `/products/new` hoặc `/inventory/restock` | Spring Security chặn với HTTP `403 Forbidden`. |
| **TC-08** | Đổi giá sản phẩm sau khi đã bán | `OrderLine` của đơn cũ vẫn giữ nguyên đơn giá tại thời điểm bán. |

---

## 9. Gợi ý chuẩn bị bảo vệ (8 câu hỏi trọng tâm)
1. **Luồng bán hàng:** Trình bày theo `Sequence Diagram 5.1`, nhấn mạnh bước kiểm tra tồn kho và `@Transactional`.
2. **Trách nhiệm các lớp:** Giải thích rõ phân tầng `Controller → Service → Salespoint/Repository`.
3. **Vai trò Salespoint:** Chỉ rõ 4 module đã dùng (`Catalog`, `UniqueInventory`, `Cart/OrderManagement`, `UserAccountManagement`) và phần nhóm mở rộng (`PetProduct`, `StockReceipt`, `CheckoutService`).
4. **Kiểm tra tồn kho ở đâu?** Kiểm tra ở tầng `InventoryService.validateStockForCart()` trước khi gọi `OrderManagement.completeOrder()`, không chỉ kiểm tra ở HTML.
5. **Lỗi giữa chừng thì sao?** `@Transactional` trên `CheckoutService.checkout()` rollback toàn bộ thay đổi DB (cả `Order` lẫn `UniqueInventory`).
6. **Phân quyền ở đâu?** Ở `SecurityConfig` + `@PreAuthorize` trên các method Controller/Service (phía server), Thymeleaf `sec:authorize` chỉ hỗ trợ ẩn/hiện giao diện.
7. **Design Pattern:** Giải thích `CheckoutService` (Facade) và `PaymentStrategy` (Strategy) theo 4 tiêu chí ở Mục 7.
8. **Nếu thêm chức năng mới (ví dụ giảm giá `EX-05`)?** Chỉ cần thêm `DiscountStrategy` và gọi trong `CheckoutService` mà không làm vỡ cấu trúc `Catalog`/`Inventory`.

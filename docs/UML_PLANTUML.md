# BỘ SƠ ĐỒ UML CHUẨN PLANTUML (ĐỀ TÀI 11 — PET SHOP SALESPOINT)

Tài liệu này cung cấp đầy đủ **6 sơ đồ UML** theo đúng yêu cầu Báo cáo đồ án (Chương 2, Chương 3, Chương 4) bằng mã **PlantUML**, chuẩn hóa ký hiệu và quan hệ UML (`Inheritance`, `Realization`, `Composition`, `Aggregation`, `Association`, `Dependency`, `<<include>>`, `<<extend>>`).

> **Cách render ra ảnh PNG/SVG để chèn vào Word/Báo cáo:**
> - Cách 1: Copy từng khối `@startuml ... @enduml` dán vào https://www.plantuml.com/plantuml/uml/
> - Cách 2: Cài plugin **PlantUML Integration** trong IntelliJ IDEA hoặc **PlantUML** trong VS Code.

---

## 1. Use Case Diagram (Chương 2.6.1)

**Chuẩn quan hệ UML áp dụng:**
- **Association (`--`):** Tác nhân tương tác trực tiếp với Use Case.
- **`<<include>>` (`..>`):** Use Case cơ sở bắt buộc phải gọi Use Case phụ để hoàn thành.
- **`<<extend>>` (`<..`):** Use Case mở rộng tùy chọn, bổ sung hành vi cho Use Case cơ sở (mũi tên hướng về Use Case cơ sở).

```plantuml
@startuml UseCaseDiagram
!pragma layout smetana
left to right direction
skinparam packageStyle rectangle
skinparam nodesep 25
skinparam ranksep 95

actor "Người dùng" as User
actor "Quản lý cửa hàng" as Manager
actor "Nhân viên bán hàng" as Staff

User <|-- Manager
User <|-- Staff

rectangle "Hệ thống Quản lý Bán hàng Đồ dùng Thú cưng" {
    usecase "Đăng nhập / Đăng xuất" as UC_Auth
    usecase "Tra cứu lịch sử đơn hàng" as UC_Orders
    usecase "Xem tồn kho và nhập hàng" as UC_Inventory
    usecase "Quản lý danh mục sản phẩm" as UC_Products
    usecase "Bán hàng tại quầy" as UC_Sale

    usecase "In hoặc lưu hóa đơn PDF" as UC_Print
    usecase "Lọc theo loại thú cưng\nvà nhóm hàng" as UC_Filter
    usecase "Kiểm tra tồn kho và hạn sử dụng" as UC_CheckStock
    usecase "Tính tiền tự động tại máy chủ" as UC_Calc
}

User -- UC_Auth
User -- UC_Orders
Manager -- UC_Inventory
Manager -- UC_Products
Staff -- UC_Sale

UC_Orders <.. UC_Print : <<extend>>
UC_Products <.. UC_Filter : <<extend>>
UC_Sale <.. UC_Filter : <<extend>>
UC_Sale ..> UC_CheckStock : <<include>>
UC_Sale ..> UC_Calc : <<include>>
@enduml
```

---

## 2. Analysis Class Diagram (Chương 3.2)

**Chuẩn quan hệ UML áp dụng (chỉ gồm lớp khái niệm miền nghiệp vụ, không chứa lớp kỹ thuật):**
- **Composition (`*--`):** Sở hữu vòng đời chặt chẽ (`Cart` sở hữu `CartItem`, `Order` sở hữu `OrderLine`; xóa `Order` thì `OrderLine` mất theo).
- **Association (`--`):** Liên kết hai chiều/có bội số rõ ràng (`1`–`1`, `1`–`0..*`).
- **Directed Association (`-->`):** Tham chiếu có hướng (`CartItem` tham chiếu tới `PetProduct`, `OrderLine` lưu snapshot tham chiếu `PetProduct`).

```plantuml
@startuml AnalysisClassDiagram
skinparam classAttributeIconSize 0

enum ProductCategory {
    FOOD
    TOY
    ACCESSORY
}

enum PetType {
    DOG
    CAT
    BIRD
    FISH
    SMALL_PET
    ALL
}

enum OrderStatus {
    OPEN
    PAID
    COMPLETED
    CANCELLED
}

enum PaymentType {
    CASH
    BANK_TRANSFER
    CARD
}

class UserAccount {
    +username : String
    +role : String
    +enabled : boolean
}

class PetProduct {
    +sku : String
    +name : String
    +price : MonetaryAmount
    +category : ProductCategory
    +petType : PetType
    +weightGrams : Integer
    +expiryDate : LocalDate
    +active : boolean
    +isExpired(today : LocalDate) : boolean
}

class InventoryItem {
    +quantity : Quantity
    +increase(qty : int) : void
    +decrease(qty : int) : void
}

class StockReceipt {
    +quantityAdded : int
    +createdAt : LocalDateTime
    +note : String
}

class Cart {
    +getTotal() : MonetaryAmount
    +addOrUpdateItem(product : PetProduct, qty : int) : void
    +clear() : void
}

class CartItem {
    +quantity : Quantity
    +getSubtotal() : MonetaryAmount
}

class Order {
    +dateCreated : LocalDateTime
    +status : OrderStatus
    +paymentType : PaymentType
    +getTotal() : MonetaryAmount
}

class OrderLine {
    +productName : String
    +unitPrice : MonetaryAmount
    +quantity : Quantity
}

PetProduct "1" -- "1" InventoryItem : tracks >
PetProduct "1" -- "0..*" StockReceipt : restocked by >
UserAccount "1" -- "0..*" StockReceipt : records >

Cart "1" *-- "0..*" CartItem : contains >
CartItem "0..*" --> "1" PetProduct : refers to >

UserAccount "1" -- "0..*" Order : places >
Order "1" *-- "1..*" OrderLine : consists of >
OrderLine "0..*" --> "1" PetProduct : snapshot of >

PetProduct --> ProductCategory
PetProduct --> PetType
Order --> OrderStatus
Order --> PaymentType
@enduml
```

---

## 3. Sequence Diagram 1 — Luồng bán hàng chính (`UC-04`, Chương 3.3)

**Chuẩn UML:** Gọi đồng bộ (`->`), trả về (`-->`), kích hoạt `activate/deactivate`, khối điều kiện `alt / else` và vòng lặp `loop`.

```plantuml
@startuml Sequence_Sale_Flow
autonumber
actor "Nhân viên\n(ROLE_STAFF)" as Staff
participant "CartController" as Ctrl
participant "CheckoutService\n<<Facade>>" as CS
participant "InventoryService" as IS
participant "UniqueInventory\n<<Salespoint>>" as Inv
participant "PaymentStrategy\n<<Strategy>>" as PS
participant "OrderManagement\n<<Salespoint>>" as OM

Staff -> Ctrl : POST /cart/checkout (paymentType)
activate Ctrl

Ctrl -> CS : checkout(cart, userAccount, paymentType)
activate CS

alt Giỏ hàng rỗng hoặc có sản phẩm ngừng bán / hết hạn
    CS --> Ctrl : throw IllegalStateException
    Ctrl --> Staff : Hiển thị thông báo lỗi (giữ nguyên giỏ)
else Giỏ hàng hợp lệ về trạng thái sản phẩm
    CS -> IS : validateStockForCart(cart)
    activate IS
    loop Với mỗi CartItem trong Cart
        IS -> Inv : findByProduct(product)
        activate Inv
        Inv --> IS : Optional<UniqueInventoryItem>
        deactivate Inv
    end

    alt Tồn kho không đủ (requested > available)
        IS --> CS : throw InsufficientStockException
        deactivate IS
        CS --> Ctrl : Exception (Rollback, không tạo đơn, không trừ kho)
        Ctrl --> Staff : Thông báo sản phẩm thiếu & số tồn còn lại
    else Đủ tồn kho cho toàn bộ giỏ hàng
        IS --> CS : Hợp lệ
        deactivate IS

        CS -> PS : createPaymentMethod()
        activate PS
        PS --> CS : PaymentMethod
        deactivate PS

        CS -> OM : save(new Order(userAccount, paymentMethod))
        activate OM
        note right of CS : Chuyển CartItem -> OrderLine\n(lưu snapshot giá tại thời điểm bán)
        CS -> OM : payOrder(order)
        CS -> OM : completeOrder(order)
        OM -> Inv : Trừ số lượng tồn kho tương ứng
        OM --> CS : Order (COMPLETED)
        deactivate OM

        CS -> CS : cart.clear()
        CS --> Ctrl : Order đã hoàn tất
        deactivate CS
        Ctrl --> Staff : Redirect /orders/{id} (Hiển thị hóa đơn)
    end
end
deactivate Ctrl
@enduml
```

---

## 4. Sequence Diagram 2 — Luồng quản lý: Nhập thêm hàng (`UC-03`, Chương 3.3)

```plantuml
@startuml Sequence_Restock_Flow
autonumber
actor "Quản lý\n(ROLE_MANAGER)" as Manager
participant "Spring Security\n(@PreAuthorize)" as Sec
participant "InventoryController" as Ctrl
participant "InventoryService" as IS
participant "UniqueInventory\n<<Salespoint>>" as Inv
participant "StockReceiptRepository" as Repo

Manager -> Sec : POST /inventory/restock (productId, qty, note)
activate Sec

alt Không có quyền ROLE_MANAGER
    Sec --> Manager : HTTP 403 Forbidden
else Có quyền ROLE_MANAGER
    Sec -> Ctrl : restock(productId, qty, note, userAccount)
    deactivate Sec
    activate Ctrl

    Ctrl -> IS : restock(productId, qty, note, userAccount)
    activate IS

    alt qty <= 0 hoặc không tìm thấy sản phẩm
        IS --> Ctrl : throw IllegalArgumentException
        Ctrl --> Manager : Thông báo lỗi số lượng không hợp lệ
    else Hợp lệ (@Transactional)
        IS -> Inv : findByProductIdentifier(productId)
        activate Inv
        Inv --> IS : UniqueInventoryItem
        IS -> Inv : save(item.increaseQuantity(Quantity.of(qty)))
        deactivate Inv

        IS -> Repo : save(new StockReceipt(...))
        activate Repo
        Repo --> IS : StockReceipt
        deactivate Repo

        IS --> Ctrl : StockReceipt đã lưu
        deactivate IS
        Ctrl --> Manager : Redirect /inventory (Thông báo nhập kho thành công)
    end
    deactivate Ctrl
end
@enduml
```

---

## 5. State Machine Diagram — Vòng đời Đơn hàng (`Order`, Chương 3.4)

```plantuml
@startuml OrderStateMachine
[*] --> OPEN : Tạo đơn hàng từ Cart

OPEN --> PAID : payOrder()\n[Thanh toán mô phỏng hợp lệ]
OPEN --> CANCELLED : Hủy / Lỗi kiểm tra\n[Tồn kho không đủ hoặc hết hạn]

PAID --> COMPLETED : completeOrder()\n[Trừ tồn kho thành công]
PAID --> CANCELLED : Lỗi xử lý\n[Rollback giao dịch]

COMPLETED --> [*]
CANCELLED --> [*]
@enduml
```

---

## 6. Design Class Diagram (Chương 4.3)

**Chuẩn quan hệ UML áp dụng:**
- **Generalization / Inheritance (`<|--`):** Kế thừa lớp/interface (`Product <|-- PetProduct`, `Catalog <|-- PetProductCatalog`).
- **Realization (`<|..`):** Triển khai interface (`PaymentStrategy <|.. CashPaymentStrategy`).
- **Aggregation (`o--`):** Tập hợp đối tượng được inject (`CheckoutService` giữ danh sách `PaymentStrategy`).
- **Dependency (`..>`):** Sử dụng nhất thời (`CartController ..> CheckoutService`, `CheckoutService ..> InsufficientStockException`).
- **Association (`-->`):** Kết hợp giữa các service/repository (`InventoryService --> UniqueInventory`).

```plantuml
@startuml DesignClassDiagram
skinparam classAttributeIconSize 0

package "Salespoint Framework <<External>>" #F8FAFC {
    abstract class Product <<Salespoint>> {
        +getId() : ProductIdentifier
        +getName() : String
        +getPrice() : MonetaryAmount
    }
    interface "Catalog<T>" as Catalog <<Salespoint>> {
        +save(entity : T) : T
        +findAll() : Streamable<T>
    }
    interface "UniqueInventory<T>" as UniqueInventory <<Salespoint>> {
        +findByProduct(product : Product) : Optional<T>
        +findByProductIdentifier(id : ProductIdentifier) : Optional<T>
    }
    interface "OrderManagement<T>" as OrderManagement <<Salespoint>> {
        +save(order : T) : T
        +payOrder(order : T) : boolean
        +completeOrder(order : T) : void
        +findBy(user : UserAccount) : Streamable<T>
    }
    class UniqueInventoryItem <<Salespoint>>
    class Order <<Salespoint>>
    class Cart <<Salespoint>>
    class UserAccount <<Salespoint>>
    interface PaymentMethod <<Salespoint>>
}

package "Pet Shop Application (Nhóm phát triển)" {
    class PetProduct {
        -sku : String
        -productCategory : ProductCategory
        -petType : PetType
        -weightGrams : Integer
        -expiryDate : LocalDate
        -active : boolean
        +isExpired(today : LocalDate) : boolean
        +isSellable(today : LocalDate) : boolean
        +discontinue() : void
        +reactivate() : void
    }

    interface PetProductCatalog {
        +findByActiveTrue() : List<PetProduct>
        +findBySkuIgnoreCase(sku : String) : Optional<PetProduct>
        +findForStockUpdate(id : ProductIdentifier) : Optional<PetProduct>
    }

    class StockReceipt {
        -id : Long
        -productId : String
        -productSku : String
        -productName : String
        -quantityAdded : int
        -performedBy : String
        -createdAt : LocalDateTime
        -note : String
    }

    interface StockReceiptRepository {
        +findByProductIdOrderByCreatedAtDesc(productId : String) : List<StockReceipt>
    }

    class InventoryService {
        +getAvailableQuantity(product : PetProduct) : Quantity
        +validateStockForCart(cart : Cart) : void
        +restock(productId : ProductIdentifier, qty : int, note : String, user : UserAccount) : StockReceipt
    }

    class InsufficientStockException {
        -productName : String
        -available : int
        -requested : int
    }

    interface PaymentStrategy {
        +supports(type : PaymentType) : boolean
        +createPaymentMethod() : PaymentMethod
    }

    class CashPaymentStrategy {
        +supports(type : PaymentType) : boolean
        +createPaymentMethod() : PaymentMethod
    }

    class BankTransferPaymentStrategy {
        +supports(type : PaymentType) : boolean
        +createPaymentMethod() : PaymentMethod
    }

    class CardPaymentStrategy {
        +supports(type : PaymentType) : boolean
        +createPaymentMethod() : PaymentMethod
    }

    class CheckoutService {
        -strategies : List<PaymentStrategy>
        +checkout(cart : Cart, user : UserAccount, paymentType : PaymentType) : Order
    }

    class CartController {
        +addToCart(productId : ProductIdentifier, qty : int, cart : Cart) : String
        +checkout(paymentType : PaymentType, cart : Cart, user : UserAccount) : String
    }
}

' Inheritance / Generalization
Product <|-- PetProduct
Catalog <|-- PetProductCatalog

' Realization
PaymentStrategy <|.. CashPaymentStrategy
PaymentStrategy <|.. BankTransferPaymentStrategy
PaymentStrategy <|.. CardPaymentStrategy

' Aggregation & Association
CheckoutService o-- "1..*" PaymentStrategy : selects
CheckoutService --> InventoryService : validates stock
CheckoutService --> OrderManagement : manages
InventoryService --> UniqueInventory : uses
InventoryService --> StockReceiptRepository : persists

' Dependencies
PetProductCatalog ..> PetProduct : manages
StockReceiptRepository ..> StockReceipt : manages
UniqueInventory ..> UniqueInventoryItem : manages
OrderManagement ..> Order : manages
PaymentStrategy ..> PaymentMethod : creates
CheckoutService ..> Cart : reads & clears
CheckoutService ..> UserAccount : associates
CheckoutService ..> InsufficientStockException : throws
CartController ..> CheckoutService : invokes
@enduml
```

---

## 7. Component & Deployment Architecture Diagram (Chương 4.1 & 4.2)

```plantuml
@startuml ComponentDiagram
skinparam componentStyle uml2

actor "Người dùng\n(Trình duyệt Web)" as Browser

node "Application Server (Spring Boot Embedded Tomcat :8080)" {
    package "Presentation Layer" {
        [Thymeleaf Views\n(HTML + CSS)] as Views
        [Spring MVC Controllers] as Controllers
        [Spring Security\n(@PreAuthorize)] as Security
    }

    package "Business / Service Layer" {
        [CatalogService]
        [InventoryService]
        [CheckoutService (Facade)]
        [PaymentStrategy]
    }

    package "Salespoint Framework Core (10.0.0)" {
        [Catalog Module]
        [Inventory Module]
        [Orders & Payment Module]
        [UserAccount Module]
    }

    package "Persistence Layer" {
        [Spring Data JPA &\nHibernate ORM] as JPA
    }
}

database "MySQL 8 Server\n(petshop_salespoint)" as MySQL

Browser <--> Views : HTTP / HTML
Views --> Controllers
Controllers --> Security : kiểm tra quyền
Controllers --> [CatalogService]
Controllers --> [InventoryService]
Controllers --> [CheckoutService (Facade)]

[CheckoutService (Facade)] --> [InventoryService]
[CheckoutService (Facade)] --> [PaymentStrategy]
[CheckoutService (Facade)] --> [Orders & Payment Module]
[CatalogService] --> [Catalog Module]
[InventoryService] --> [Inventory Module]
Security --> [UserAccount Module]

[Catalog Module] --> JPA
[Inventory Module] --> JPA
[Orders & Payment Module] --> JPA
[UserAccount Module] --> JPA
[InventoryService] --> JPA : StockReceipt

JPA <--> MySQL : JDBC (MySQL Connector/J)
@enduml
```

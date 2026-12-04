-- =============================================================================
-- SCHEMA CƠ SỞ DỮ LIỆU MYSQL - PET SHOP SALESPOINT (ĐỀ TÀI 11)
-- Hệ thống Quản lý Bán hàng Cửa hàng Đồ dùng Thú cưng
-- Công nghệ: Java 21, Spring Boot 3.3.4, Salespoint Framework 10.0.0, Hibernate 6
--
-- LƯU Ý QUAN TRỌNG:
-- File này mô tả cấu trúc CSDL (phục vụ tài liệu thiết kế, vẽ ERD và khởi tạo
-- thủ công khi cần). Khi chạy ứng dụng với `spring.jpa.hibernate.ddl-auto=update`,
-- Hibernate sẽ tự động tạo/cập nhật bảng tương ứng từ các JPA Entity của
-- Salespoint Framework và các Entity mở rộng của nhóm.
-- =============================================================================

CREATE DATABASE IF NOT EXISTS petshop_salespoint
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE petshop_salespoint;

-- =============================================================================
-- PHẦN 1: CÁC BẢNG CỐT LÕI DO SALESPOINT FRAMEWORK QUẢN LÝ
-- (User Accounts, Catalog/Product + kế thừa PetProduct, Inventory, Orders)
-- =============================================================================

-- 1. Tài khoản người dùng (Salespoint: org.salespointframework.useraccount.UserAccount)
CREATE TABLE IF NOT EXISTS user_account (
    user_account_id VARCHAR(255) NOT NULL,
    username        VARCHAR(100) NOT NULL,
    password        VARCHAR(255) NOT NULL COMMENT 'Mã hóa BCrypt bởi Salespoint/Spring Security (NFR-02)',
    email           VARCHAR(150) NULL,
    firstname       VARCHAR(100) NULL,
    lastname        VARCHAR(100) NULL,
    enabled         BOOLEAN      NOT NULL DEFAULT TRUE,
    PRIMARY KEY (user_account_id),
    CONSTRAINT uk_user_account_username UNIQUE (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. Vai trò người dùng (Salespoint: Role -> ROLE_MANAGER, ROLE_STAFF)
CREATE TABLE IF NOT EXISTS user_account_roles (
    user_account_id VARCHAR(255) NOT NULL,
    roles           VARCHAR(100) NOT NULL,
    PRIMARY KEY (user_account_id, roles),
    CONSTRAINT fk_user_roles_account
        FOREIGN KEY (user_account_id) REFERENCES user_account (user_account_id)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. Danh mục sản phẩm (Salespoint Product + Nhóm kế thừa PetProduct theo SINGLE_TABLE)
--    - Cột của Salespoint: product_id, dtype, name, price, metric
--    - Cột mở rộng Đề tài 11: sku, product_category, pet_type, weight_grams, expiry_date, active, description
CREATE TABLE IF NOT EXISTS product (
    product_id       VARCHAR(255) NOT NULL,
    dtype            VARCHAR(31)  NOT NULL DEFAULT 'PetProduct' COMMENT 'JPA Inheritance Discriminator',
    name             VARCHAR(255) NOT NULL,
    price            VARCHAR(255) NOT NULL COMMENT 'Salespoint MonetaryAmount (VD: VND 150000)',
    metric           VARCHAR(50)  NOT NULL DEFAULT 'UNIT',

    -- Thuộc tính đặc thù Đề tài 11 (PetProduct extends Product)
    sku              VARCHAR(50)  NOT NULL COMMENT 'Mã SKU sản phẩm (FR-03, FR-04)',
    product_category VARCHAR(30)  NOT NULL COMMENT 'FOOD | TOY | ACCESSORY',
    pet_type         VARCHAR(30)  NOT NULL COMMENT 'DOG | CAT | BIRD | FISH | SMALL_PET | ALL (EX-04)',
    weight_grams     INT          NULL     COMMENT 'Trọng lượng sản phẩm (gram)',
    expiry_date      DATE         NULL     COMMENT 'Hạn sử dụng (bắt buộc với FOOD, có thể NULL với TOY/ACCESSORY)',
    active           BOOLEAN      NOT NULL DEFAULT TRUE COMMENT 'FALSE = Ngừng kinh doanh, không xóa cứng (FR-04, BR-07)',
    description      TEXT         NULL,

    PRIMARY KEY (product_id),
    CONSTRAINT uk_product_sku UNIQUE (sku),
    CONSTRAINT chk_product_weight CHECK (weight_grams IS NULL OR weight_grams > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. Nhãn danh mục phụ của Salespoint Product (Catalog.findByCategory)
CREATE TABLE IF NOT EXISTS product_categories (
    product_id VARCHAR(255) NOT NULL,
    categories VARCHAR(100) NOT NULL,
    PRIMARY KEY (product_id, categories),
    CONSTRAINT fk_product_categories_product
        FOREIGN KEY (product_id) REFERENCES product (product_id)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 5. Tồn kho hiện tại (Salespoint: UniqueInventoryItem - mỗi sản phẩm 1 bản ghi tồn kho)
CREATE TABLE IF NOT EXISTS inventory_item (
    inventory_item_id VARCHAR(255)   NOT NULL,
    product_id        VARCHAR(255)   NOT NULL,
    quantity_amount   DECIMAL(19, 2) NOT NULL DEFAULT 0.00,
    quantity_metric   VARCHAR(50)    NOT NULL DEFAULT 'UNIT',
    PRIMARY KEY (inventory_item_id),
    CONSTRAINT uk_inventory_product UNIQUE (product_id),
    CONSTRAINT chk_inventory_quantity CHECK (quantity_amount >= 0),
    CONSTRAINT fk_inventory_product
        FOREIGN KEY (product_id) REFERENCES product (product_id)
        ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 6. Đơn hàng bán lẻ (Salespoint: org.salespointframework.order.Order)
CREATE TABLE IF NOT EXISTS orders (
    order_id        VARCHAR(255) NOT NULL,
    user_account_id VARCHAR(255) NOT NULL COMMENT 'Nhân viên/Quản lý thực hiện giao dịch',
    date_created    DATETIME(6)  NOT NULL,
    order_status    VARCHAR(30)  NOT NULL COMMENT 'OPEN | PAID | COMPLETED | CANCELLED',
    payment_method  VARCHAR(255) NULL     COMMENT 'Phương thức thanh toán mô phỏng (Cash / Bank Transfer)',
    PRIMARY KEY (order_id),
    CONSTRAINT fk_orders_user_account
        FOREIGN KEY (user_account_id) REFERENCES user_account (user_account_id)
        ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 7. Chi tiết đơn hàng (Salespoint: OrderLine - lưu snapshot tên & giá tại thời điểm bán theo BR-07)
CREATE TABLE IF NOT EXISTS order_line (
    order_line_id      VARCHAR(255)   NOT NULL,
    order_id           VARCHAR(255)   NOT NULL,
    product_identifier VARCHAR(255)   NOT NULL COMMENT 'ID sản phẩm tại thời điểm bán',
    product_name       VARCHAR(255)   NOT NULL COMMENT 'Snapshot tên sản phẩm tại thời điểm bán',
    price              VARCHAR(255)   NOT NULL COMMENT 'Snapshot giá tiền tại thời điểm bán (MonetaryAmount)',
    quantity_amount    DECIMAL(19, 2) NOT NULL,
    quantity_metric    VARCHAR(50)    NOT NULL DEFAULT 'UNIT',
    PRIMARY KEY (order_line_id),
    CONSTRAINT chk_order_line_qty CHECK (quantity_amount > 0),
    CONSTRAINT fk_order_line_order
        FOREIGN KEY (order_id) REFERENCES orders (order_id)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- PHẦN 2: BẢNG DO NHÓM TỰ THIẾT KẾ BỔ SUNG (CUSTOM ENTITY)
-- =============================================================================

-- 8. Lịch sử phiếu nhập kho (FR-06, BR-10)
--    Salespoint UniqueInventory chỉ lưu số lượng tồn hiện tại, nên nhóm bổ sung
--    bảng stock_receipt để ghi nhận và tra cứu lại toàn bộ lịch sử nhập hàng.
CREATE TABLE IF NOT EXISTS stock_receipt (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    product_id     VARCHAR(255) NOT NULL,
    product_sku    VARCHAR(50)  NOT NULL COMMENT 'Snapshot mã SKU lúc nhập',
    product_name   VARCHAR(255) NOT NULL COMMENT 'Snapshot tên sản phẩm lúc nhập',
    quantity_added INT          NOT NULL,
    performed_by   VARCHAR(100) NOT NULL COMMENT 'Username quản lý thực hiện nhập kho',
    created_at     DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    note           VARCHAR(500) NULL     COMMENT 'Ghi chú lô hàng / lý do nhập',
    PRIMARY KEY (id),
    CONSTRAINT chk_stock_receipt_qty CHECK (quantity_added > 0),
    CONSTRAINT fk_stock_receipt_product
        FOREIGN KEY (product_id) REFERENCES product (product_id)
        ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- PHẦN 3: CHỈ MỤC (INDEXES) PHỤC VỤ TÌM KIẾM, LỌC & TRA CỨU
-- =============================================================================

-- Tìm kiếm & lọc sản phẩm theo loại thú cưng, nhóm hàng, trạng thái (FR-03, EX-04)
CREATE INDEX idx_product_pet_active      ON product (pet_type, active);
CREATE INDEX idx_product_category_active ON product (product_category, active);
CREATE INDEX idx_product_name            ON product (name);
CREATE INDEX idx_product_expiry          ON product (expiry_date);

-- Tra cứu lịch sử đơn hàng theo nhân viên & thời gian (FR-12)
CREATE INDEX idx_orders_user_date        ON orders (user_account_id, date_created);
CREATE INDEX idx_orders_status_date      ON orders (order_status, date_created);

-- Tra cứu lịch sử nhập kho theo sản phẩm & thời gian (FR-06)
CREATE INDEX idx_stock_receipt_prod_date ON stock_receipt (product_id, created_at);

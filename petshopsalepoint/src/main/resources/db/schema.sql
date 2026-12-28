-- =============================================================================
-- SCHEMA CƠ SỞ DỮ LIỆU MYSQL 8.0.45 - PET SHOP SALESPOINT (ĐỀ TÀI 11)
-- Hệ thống Quản lý Bán hàng Cửa hàng Đồ dùng Thú cưng
-- Công nghệ: Java 21, Spring Boot 3.3.4, Salespoint Framework 10.0.0, Hibernate 6.5.3
--
-- LƯU Ý QUAN TRỌNG:
-- File này đã được đồng bộ 100% với cấu trúc bảng/cột thực tế trên MySQL 8.0.45
-- do Hibernate 6.5.3 và Salespoint Framework 10.0.0 sinh ra cho schema
-- `petshop_salespoint` (khi chạy với `spring.jpa.hibernate.ddl-auto=update`).
-- =============================================================================

CREATE DATABASE IF NOT EXISTS petshop_salespoint
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE petshop_salespoint;

-- =============================================================================
-- PHẦN 1: CÁC BẢNG CỐT LÕI DO SALESPOINT FRAMEWORK 10.0.0 QUẢN LÝ
-- (User Accounts, Catalog/Product + PetProduct, UniqueInventory, Orders, ChargeLine)
-- =============================================================================

-- 1. Tài khoản người dùng (org.salespointframework.useraccount.UserAccount)
--    Lưu ý: Salespoint 10 lưu mật khẩu đã băm BCrypt ở cột `value` (không phải `password`).
CREATE TABLE IF NOT EXISTS user_account (
    user_account_id VARCHAR(255) NOT NULL,
    username        VARCHAR(255) NOT NULL,
    value           VARCHAR(255) NULL     COMMENT 'Mật khẩu mã hóa BCrypt bởi Salespoint/Spring Security (NFR-02)',
    email           VARCHAR(255) NULL,
    firstname       VARCHAR(255) NULL,
    lastname        VARCHAR(255) NULL,
    enabled         BIT(1)       NOT NULL DEFAULT b'1',
    PRIMARY KEY (user_account_id),
    CONSTRAINT uk_user_account_username UNIQUE (username),
    CONSTRAINT uk_user_account_email    UNIQUE (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. Vai trò người dùng (Salespoint Role -> ROLE_MANAGER, ROLE_STAFF)
CREATE TABLE IF NOT EXISTS user_account_roles (
    user_account_user_account_id VARCHAR(255) NOT NULL,
    name                         VARCHAR(255) NULL,
    KEY idx_user_account_roles_uid (user_account_user_account_id),
    CONSTRAINT fk_user_account_roles_user
        FOREIGN KEY (user_account_user_account_id) REFERENCES user_account (user_account_id)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. Danh mục sản phẩm (Salespoint Product + PetProduct kế thừa SINGLE_TABLE)
CREATE TABLE IF NOT EXISTS product (
    product_id       VARCHAR(255) NOT NULL,
    dtype            VARCHAR(31)  NOT NULL COMMENT 'JPA Discriminator (PetProduct)',
    name             VARCHAR(255) NULL,
    price            VARCHAR(255) NULL     COMMENT 'Salespoint MonetaryAmount (VD: VND 50000)',
    metric           TINYINT      NULL     COMMENT 'Salespoint Metric enum ordinal',

    -- Thuộc tính mở rộng Đề tài 11 (PetProduct extends Product)
    sku              VARCHAR(50)  NOT NULL COMMENT 'Mã SKU duy nhất (FR-03, FR-04, BR-11)',
    product_category ENUM('ACCESSORY', 'FOOD', 'TOY') NOT NULL,
    pet_type         ENUM('ALL', 'BIRD', 'CAT', 'DOG', 'FISH', 'SMALL_PET') NOT NULL COMMENT 'Loại thú cưng (EX-04)',
    weight_grams     INT          NULL     COMMENT 'Khối lượng tịnh (gram)',
    expiry_date      DATE         NULL     COMMENT 'Hạn sử dụng (bắt buộc với FOOD, BR-03)',
    active           BIT(1)       NOT NULL DEFAULT b'1' COMMENT '0 = Ngừng kinh doanh, không xóa cứng (FR-04, BR-08)',
    description      VARCHAR(1000) NULL,

    PRIMARY KEY (product_id),
    CONSTRAINT uk_product_sku UNIQUE (sku)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. Nhãn danh mục phụ của Salespoint Product (Catalog.findByCategory)
CREATE TABLE IF NOT EXISTS product_categories (
    product_product_id VARCHAR(255) NOT NULL,
    categories         VARCHAR(255) NULL,
    KEY idx_product_categories_pid (product_product_id),
    CONSTRAINT fk_product_categories_product
        FOREIGN KEY (product_product_id) REFERENCES product (product_id)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 5. Tồn kho hiện tại (Salespoint UniqueInventoryItem - 1 sản phẩm tối đa 1 bản ghi tồn)
CREATE TABLE IF NOT EXISTS unique_inventory_item (
    inventory_item_id  VARCHAR(255)   NOT NULL,
    product_product_id VARCHAR(255)   NULL,
    quantity_amount    DECIMAL(38, 2) NULL,
    quantity_metric    TINYINT        NULL,
    PRIMARY KEY (inventory_item_id),
    CONSTRAINT uk_unique_inventory_product UNIQUE (product_product_id),
    CONSTRAINT fk_unique_inventory_product
        FOREIGN KEY (product_product_id) REFERENCES product (product_id)
        ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 6. Đơn hàng bán lẻ (org.salespointframework.order.Order)
CREATE TABLE IF NOT EXISTS orders (
    order_id        VARCHAR(255) NOT NULL,
    user_account_id VARCHAR(255) NULL     COMMENT 'Tài khoản nhân viên/quản lý lập đơn (BR-10)',
    date_created    DATETIME(6)  NULL,
    order_status    ENUM('CANCELED', 'COMPLETED', 'OPEN', 'PAID') NULL,
    payment_method  LONGBLOB     NULL     COMMENT 'Serialized Salespoint PaymentMethod (CASH/BANK_TRANSFER/CARD)',
    PRIMARY KEY (order_id),
    KEY idx_orders_user_account (user_account_id),
    CONSTRAINT fk_orders_user_account
        FOREIGN KEY (user_account_id) REFERENCES user_account (user_account_id)
        ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 7. Chi tiết dòng đơn hàng (org.salespointframework.order.OrderLine)
--    Lưu snapshot product_id, product_name và thành tiền dòng (price) tại thời điểm bán (BR-08).
--    Liên kết với `orders` thông qua bảng trung gian `orders_order_lines` (không có cột order_id trực tiếp).
CREATE TABLE IF NOT EXISTS order_line (
    order_line_id   VARCHAR(255)   NOT NULL,
    product_id      VARCHAR(255)   NULL COMMENT 'ID sản phẩm tại thời điểm bán',
    product_name    VARCHAR(255)   NULL COMMENT 'Snapshot tên sản phẩm tại thời điểm bán',
    price           VARCHAR(255)   NULL COMMENT 'Snapshot thành tiền cả dòng (unitPrice * qty, MonetaryAmount)',
    quantity_amount DECIMAL(38, 2) NULL,
    quantity_metric TINYINT        NULL,
    PRIMARY KEY (order_line_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 8. Bảng trung gian liên kết Đơn hàng - Dòng đơn hàng (Salespoint 10 JoinTable)
CREATE TABLE IF NOT EXISTS orders_order_lines (
    order_order_id            VARCHAR(255) NOT NULL,
    order_lines_order_line_id VARCHAR(255) NOT NULL,
    PRIMARY KEY (order_lines_order_line_id),
    KEY idx_orders_order_lines_oid (order_order_id),
    CONSTRAINT fk_ool_order
        FOREIGN KEY (order_order_id) REFERENCES orders (order_id)
        ON DELETE CASCADE,
    CONSTRAINT fk_ool_order_line
        FOREIGN KEY (order_lines_order_line_id) REFERENCES order_line (order_line_id)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 9. Dòng phụ phí đơn hàng (Salespoint ChargeLine - thêm 0 VND để tránh lệch tiền tệ EUR/VND)
CREATE TABLE IF NOT EXISTS charge_line (
    charge_line_id VARCHAR(255) NOT NULL,
    description    VARCHAR(255) NULL,
    price          VARCHAR(255) NULL,
    PRIMARY KEY (charge_line_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS orders_charge_lines (
    order_order_id              VARCHAR(255) NOT NULL,
    charge_lines_charge_line_id VARCHAR(255) NOT NULL,
    PRIMARY KEY (charge_lines_charge_line_id),
    KEY idx_orders_charge_lines_oid (order_order_id),
    CONSTRAINT fk_ocl_order
        FOREIGN KEY (order_order_id) REFERENCES orders (order_id)
        ON DELETE CASCADE,
    CONSTRAINT fk_ocl_charge_line
        FOREIGN KEY (charge_lines_charge_line_id) REFERENCES charge_line (charge_line_id)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- PHẦN 2: BẢNG DO NHÓM TỰ THIẾT KẾ BỔ SUNG (CUSTOM ENTITY)
-- =============================================================================

-- 10. Lịch sử phiếu nhập kho (FR-06, BR-12)
--     Salespoint UniqueInventory chỉ lưu số lượng tồn hiện tại, nên nhóm bổ sung
--     bảng stock_receipt để ghi nhận và tra cứu lại toàn bộ lịch sử nhập hàng.
CREATE TABLE IF NOT EXISTS stock_receipt (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    created_at     DATETIME(6)  NOT NULL,
    note           VARCHAR(500) NULL     COMMENT 'Ghi chú lô hàng / lý do nhập',
    performed_by   VARCHAR(100) NOT NULL COMMENT 'Username quản lý thực hiện nhập kho',
    product_id     VARCHAR(255) NOT NULL,
    product_name   VARCHAR(255) NOT NULL COMMENT 'Snapshot tên sản phẩm lúc nhập',
    product_sku    VARCHAR(50)  NOT NULL COMMENT 'Snapshot mã SKU lúc nhập',
    quantity_added INT          NOT NULL,
    PRIMARY KEY (id),
    KEY idx_stock_receipt_prod_date (product_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- PHẦN 3: CHỈ MỤC BỔ SUNG PHỤC VỤ TÌM KIẾM, LỌC & TRA CỨU
-- =============================================================================
CREATE INDEX idx_product_pet_active      ON product (pet_type, active);
CREATE INDEX idx_product_category_active ON product (product_category, active);
CREATE INDEX idx_product_name            ON product (name);
CREATE INDEX idx_product_expiry          ON product (expiry_date);
CREATE INDEX idx_orders_user_date        ON orders (user_account_id, date_created);
CREATE INDEX idx_orders_status_date      ON orders (order_status, date_created);

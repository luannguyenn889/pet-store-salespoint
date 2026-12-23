package org.example.catalog;

/**
 * Nhóm sản phẩm đồ dùng thú cưng theo đề tài 11 (FR-04, EX-04).
 */
public enum ProductCategory {
    FOOD("Thức ăn"),
    TOY("Đồ chơi"),
    ACCESSORY("Phụ kiện");

    private final String label;

    ProductCategory(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}

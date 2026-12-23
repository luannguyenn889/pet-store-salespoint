package org.example.catalog;

/**
 * Loại thú cưng áp dụng cho sản phẩm (FR-04, EX-04).
 */
public enum PetType {
    DOG("Chó"),
    CAT("Mèo"),
    BIRD("Chim"),
    FISH("Cá"),
    SMALL_PET("Thú nhỏ"),
    ALL("Dùng chung");

    private final String label;

    PetType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}

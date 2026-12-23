package org.example.inventory;

import java.time.LocalDate;

import org.example.catalog.PetProduct;

/**
 * Dữ liệu hiển thị một dòng tồn kho kết hợp thông tin sản phẩm và số lượng hiện có (FR-05).
 */
public record InventoryItemView(
        String productId,
        String sku,
        String name,
        String categoryLabel,
        String petTypeLabel,
        LocalDate expiryDate,
        boolean expired,
        boolean active,
        int quantity) {

    public static InventoryItemView from(PetProduct product, int quantity, LocalDate today) {
        return new InventoryItemView(
                product.getId().toString(),
                product.getSku(),
                product.getName(),
                product.getProductCategory().getLabel(),
                product.getPetType().getLabel(),
                product.getExpiryDate(),
                product.isExpired(today),
                product.isActive(),
                quantity
        );
    }

    public boolean isOutOfStock() {
        return quantity == 0;
    }

    public boolean isLowStock() {
        return quantity >= 1 && quantity <= 5;
    }
}

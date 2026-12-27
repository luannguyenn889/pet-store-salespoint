package org.example.catalog;

import java.time.LocalDate;
import java.util.Objects;

import javax.money.MonetaryAmount;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import org.salespointframework.catalog.Product;
import org.salespointframework.quantity.Metric;

/**
 * Thực thể sản phẩm đồ dùng thú cưng mở rộng từ {@link Product} của Salespoint.
 * Bổ sung các thuộc tính đặc thù đề tài 11: SKU, nhóm hàng, loại thú cưng,
 * trọng lượng tịnh (gram), hạn sử dụng và trạng thái kinh doanh (ngừng bán thay vì xóa cứng).
 */
@Entity
public class PetProduct extends Product {
    public static final String CATEGORY_DISCONTINUED = "DISCONTINUED";

    @Column(name = "sku", nullable = false, unique = true, length = 50)
    private String sku;

    @Enumerated(EnumType.STRING)
    @Column(name = "product_category", nullable = false, length = 30)
    private ProductCategory productCategory;

    @Enumerated(EnumType.STRING)
    @Column(name = "pet_type", nullable = false, length = 30)
    private PetType petType;

    @Column(name = "weight_grams")
    private Integer weightGrams;

    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    @Column(name = "description", length = 1000)
    private String description;

    @SuppressWarnings("deprecation")
    protected PetProduct() {
        // Yêu cầu bởi JPA/Hibernate
    }

    public PetProduct(
            String sku,
            String name,
            MonetaryAmount price,
            ProductCategory productCategory,
            PetType petType,
            Integer weightGrams,
            LocalDate expiryDate,
            String description) {
        super(name, price, Metric.UNIT);
        this.sku = normalizeSku(sku);
        this.productCategory = Objects.requireNonNull(productCategory, "Nhóm sản phẩm không được để trống.");
        this.petType = Objects.requireNonNull(petType, "Loại thú cưng không được để trống.");
        this.weightGrams = weightGrams;
        this.expiryDate = expiryDate;
        this.description = normalizeText(description);
        this.active = true;
        syncSalespointCategories();
    }

    public String getSku() {
        return sku;
    }

    public ProductCategory getProductCategory() {
        return productCategory;
    }

    public PetType getPetType() {
        return petType;
    }

    public Integer getWeightGrams() {
        return weightGrams;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public boolean isActive() {
        return active;
    }

    public String getDescription() {
        return description;
    }

    public long getPriceVnd() {
        return getPrice().getNumber().longValueExact();
    }

    /**
     * BR-03: Kiểm tra sản phẩm thức ăn đã quá hạn sử dụng hay chưa.
     */
    public boolean isExpired(LocalDate today) {
        if (productCategory != ProductCategory.FOOD || expiryDate == null) {
            return false;
        }
        LocalDate reference = today == null ? LocalDate.now() : today;
        return expiryDate.isBefore(reference);
    }

    /**
     * Kiểm tra sản phẩm đủ điều kiện bán tại quầy (BR-02, BR-03).
     */
    public boolean isSellable(LocalDate today) {
        return active && !isExpired(today);
    }

    /**
     * FR-04 & BR-08: Ngừng kinh doanh sản phẩm (không xóa vật lý để bảo toàn lịch sử đơn hàng).
     */
    public void discontinue() {
        this.active = false;
        addCategory(CATEGORY_DISCONTINUED);
    }

    /**
     * FR-04: Mở bán lại sản phẩm đã ngừng kinh doanh.
     */
    public void reactivate() {
        this.active = true;
        removeCategory(CATEGORY_DISCONTINUED);
    }

    /**
     * Cập nhật thông tin sản phẩm và đồng bộ lại nhãn danh mục Salespoint.
     */
    public void updateDetails(
            String sku,
            String name,
            MonetaryAmount price,
            ProductCategory productCategory,
            PetType petType,
            Integer weightGrams,
            LocalDate expiryDate,
            String description) {
        clearPreviousSalespointCategories();
        this.sku = normalizeSku(sku);
        setName(name);
        setPrice(price);
        this.productCategory = Objects.requireNonNull(productCategory, "Nhóm sản phẩm không được để trống.");
        this.petType = Objects.requireNonNull(petType, "Loại thú cưng không được để trống.");
        this.weightGrams = weightGrams;
        this.expiryDate = expiryDate;
        this.description = normalizeText(description);
        syncSalespointCategories();
    }

    private void clearPreviousSalespointCategories() {
        if (this.productCategory != null) {
            removeCategory(this.productCategory.name());
        }
        if (this.petType != null) {
            removeCategory(this.petType.name());
        }
    }

    private void syncSalespointCategories() {
        addCategory(this.productCategory.name());
        addCategory(this.petType.name());
        if (this.active) {
            removeCategory(CATEGORY_DISCONTINUED);
        } else {
            addCategory(CATEGORY_DISCONTINUED);
        }
    }

    private static String normalizeSku(String rawSku) {
        return Objects.requireNonNull(rawSku, "Mã SKU không được để trống.").trim().toUpperCase();
    }

    private static String normalizeText(String raw) {
        if (raw == null) {
            return null;
        }
        String trimmed = raw.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}

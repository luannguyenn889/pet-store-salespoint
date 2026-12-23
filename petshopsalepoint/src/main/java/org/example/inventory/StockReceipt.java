package org.example.inventory;

import java.time.LocalDateTime;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Thực thể lưu lịch sử phiếu nhập kho (FR-06, BR-12).
 * Bổ sung cho {@code UniqueInventory} của Salespoint vì Salespoint chỉ lưu số lượng tồn hiện tại.
 */
@Entity
@Table(name = "stock_receipt")
public class StockReceipt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "product_id", nullable = false, length = 255)
    private String productId;

    @Column(name = "product_sku", nullable = false, length = 50)
    private String productSku;

    @Column(name = "product_name", nullable = false, length = 255)
    private String productName;

    @Column(name = "quantity_added", nullable = false)
    private int quantityAdded;

    @Column(name = "performed_by", nullable = false, length = 100)
    private String performedBy;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "note", length = 500)
    private String note;

    protected StockReceipt() {
        // Yêu cầu bởi JPA/Hibernate
    }

    public StockReceipt(
            String productId,
            String productSku,
            String productName,
            int quantityAdded,
            String performedBy,
            LocalDateTime createdAt,
            String note) {
        if (quantityAdded <= 0) {
            throw new IllegalArgumentException("Số lượng nhập kho phải lớn hơn 0.");
        }
        this.productId = Objects.requireNonNull(productId, "Mã sản phẩm không được để trống.");
        this.productSku = Objects.requireNonNull(productSku, "Mã SKU không được để trống.");
        this.productName = Objects.requireNonNull(productName, "Tên sản phẩm không được để trống.");
        this.quantityAdded = quantityAdded;
        this.performedBy = Objects.requireNonNull(performedBy, "Người thực hiện không được để trống.");
        this.createdAt = createdAt == null ? LocalDateTime.now() : createdAt;
        this.note = (note == null || note.isBlank()) ? null : note.trim();
    }

    public Long getId() {
        return id;
    }

    public String getProductId() {
        return productId;
    }

    public String getProductSku() {
        return productSku;
    }

    public String getProductName() {
        return productName;
    }

    public int getQuantityAdded() {
        return quantityAdded;
    }

    public String getPerformedBy() {
        return performedBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public String getNote() {
        return note;
    }
}

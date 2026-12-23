package org.example.inventory;

/**
 * Ngoại lệ khi số lượng yêu cầu mua vượt quá tồn kho hiện có (BR-05, BR-06).
 */
public class InsufficientStockException extends RuntimeException {
    private final String productName;
    private final String productSku;
    private final int available;
    private final int requested;

    public InsufficientStockException(String productName, String productSku, int available, int requested) {
        super("Không đủ tồn kho cho sản phẩm " + productName
                + (productSku != null && !productSku.isBlank() ? " (" + productSku + ")" : "")
                + ": hiện còn " + available + ", yêu cầu " + requested + ".");
        this.productName = productName;
        this.productSku = productSku;
        this.available = available;
        this.requested = requested;
    }

    public String getProductName() {
        return productName;
    }

    public String getProductSku() {
        return productSku;
    }

    public int getAvailable() {
        return available;
    }

    public int getRequested() {
        return requested;
    }
}

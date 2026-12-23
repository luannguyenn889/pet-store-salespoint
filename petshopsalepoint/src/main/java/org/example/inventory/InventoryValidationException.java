package org.example.inventory;

/**
 * Ngoại lệ nghiệp vụ khi yêu cầu nhập kho không hợp lệ (BR-01).
 */
public class InventoryValidationException extends RuntimeException {
    public InventoryValidationException(String message) {
        super(message);
    }
}

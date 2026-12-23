package org.example.catalog;

/**
 * Ngoại lệ nghiệp vụ khi dữ liệu sản phẩm vi phạm quy tắc (BR-02, BR-03, BR-11).
 */
public class CatalogValidationException extends RuntimeException {
    public CatalogValidationException(String message) {
        super(message);
    }
}

package org.example.catalog;

import java.util.Locale;

import org.springframework.data.jpa.domain.Specification;

/**
 * Specification Pattern cho tìm kiếm và lọc sản phẩm theo nhiều tiêu chí động (FR-03, EX-04):
 * từ khóa (tên hoặc SKU), nhóm hàng, loại thú cưng và trạng thái kinh doanh.
 */
public final class PetProductSpecification {

    private PetProductSpecification() {
    }

    public static Specification<PetProduct> matchesKeyword(String keyword) {
        return (root, query, cb) -> {
            if (keyword == null || keyword.isBlank()) {
                return null;
            }
            String pattern = "%" + keyword.trim().toLowerCase(Locale.ROOT) + "%";
            return cb.or(
                    cb.like(cb.lower(root.get("name")), pattern),
                    cb.like(cb.lower(root.get("sku")), pattern)
            );
        };
    }

    public static Specification<PetProduct> hasCategory(ProductCategory category) {
        return (root, query, cb) -> category == null ? null : cb.equal(root.get("productCategory"), category);
    }

    public static Specification<PetProduct> hasPetType(PetType petType) {
        return (root, query, cb) -> petType == null ? null : cb.equal(root.get("petType"), petType);
    }

    public static Specification<PetProduct> hasActive(Boolean active) {
        return (root, query, cb) -> active == null ? null : cb.equal(root.get("active"), active);
    }
}

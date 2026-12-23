package org.example.catalog;

import java.util.List;
import java.util.Optional;

import org.salespointframework.catalog.Catalog;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/**
 * Kho lưu trữ danh mục sản phẩm kế thừa {@link Catalog} của Salespoint
 * và mở rộng {@link JpaSpecificationExecutor} để hỗ trợ bộ lọc đa tiêu chí (FR-03, EX-04).
 */
public interface PetProductCatalog extends Catalog<PetProduct>, JpaSpecificationExecutor<PetProduct> {

    Optional<PetProduct> findBySkuIgnoreCase(String sku);

    List<PetProduct> findByActiveTrue();
}

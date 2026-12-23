package org.example.catalog;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.salespointframework.catalog.Catalog;
import org.salespointframework.catalog.Product.ProductIdentifier;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Kho lưu trữ danh mục sản phẩm kế thừa {@link Catalog} của Salespoint
 * và mở rộng {@link JpaSpecificationExecutor} để hỗ trợ bộ lọc đa tiêu chí (FR-03, EX-04).
 */
public interface PetProductCatalog extends Catalog<PetProduct>, JpaSpecificationExecutor<PetProduct> {

    Optional<PetProduct> findBySkuIgnoreCase(String sku);

    List<PetProduct> findByActiveTrue();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select product from PetProduct product where product.id = :id")
    Optional<PetProduct> findForStockUpdate(@Param("id") ProductIdentifier id);
}

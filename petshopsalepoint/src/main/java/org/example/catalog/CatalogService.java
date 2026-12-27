package org.example.catalog;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.javamoney.moneta.Money;
import org.salespointframework.catalog.Product.ProductIdentifier;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Dịch vụ nghiệp vụ quản lý danh mục sản phẩm đồ dùng thú cưng (FR-03, FR-04, EX-04).
 * Đảm bảo các quy tắc BR-02, BR-03, BR-08, BR-09, BR-11 và đồng bộ tồn kho ban đầu với Salespoint.
 */
@Service
public class CatalogService {
    private static final String CURRENCY_VND = "VND";

    private final PetProductCatalog catalog;
    private final UniqueInventory<UniqueInventoryItem> inventory;

    public CatalogService(PetProductCatalog catalog, UniqueInventory<UniqueInventoryItem> inventory) {
        this.catalog = catalog;
        this.inventory = inventory;
    }

    /**
     * FR-03 & EX-04: Tìm kiếm theo tên/SKU và lọc theo nhóm hàng, loại thú cưng, trạng thái kinh doanh.
     */
    @PreAuthorize("hasAnyRole('MANAGER', 'STAFF')")
    @Transactional(readOnly = true)
    public List<PetProduct> searchProducts(
            String keyword,
            ProductCategory category,
            PetType petType,
            String statusFilter) {
        Boolean activeFilter = parseStatusFilter(statusFilter);
        Specification<PetProduct> spec = Specification
                .where(PetProductSpecification.matchesKeyword(keyword))
                .and(PetProductSpecification.hasCategory(category))
                .and(PetProductSpecification.hasPetType(petType))
                .and(PetProductSpecification.hasActive(activeFilter));
        return catalog.findAll(spec, Sort.by(Sort.Direction.ASC, "sku"));
    }

    @PreAuthorize("hasAnyRole('MANAGER', 'STAFF')")
    @Transactional(readOnly = true)
    public List<PetProduct> findAllProducts() {
        return catalog.findAll().stream()
                .sorted(Comparator.comparing(PetProduct::getSku, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    /**
     * Trả về danh sách sản phẩm đủ điều kiện bán tại quầy (đang kinh doanh và chưa hết hạn) cho TV2.
     */
    @PreAuthorize("hasAnyRole('MANAGER', 'STAFF')")
    @Transactional(readOnly = true)
    public List<PetProduct> findSellableProducts() {
        LocalDate today = LocalDate.now();
        return catalog.findByActiveTrue().stream()
                .filter(p -> p.isSellable(today))
                .sorted(Comparator.comparing(PetProduct::getSku, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    @PreAuthorize("hasAnyRole('MANAGER', 'STAFF')")
    @Transactional(readOnly = true)
    public PetProduct getById(String rawId) {
        if (rawId == null || rawId.isBlank()) {
            throw new ProductNotFoundException("Không tìm thấy sản phẩm.");
        }
        return getById(ProductIdentifier.of(rawId.trim()));
    }

    @PreAuthorize("hasAnyRole('MANAGER', 'STAFF')")
    @Transactional(readOnly = true)
    public PetProduct getById(ProductIdentifier id) {
        if (id == null) {
            throw new ProductNotFoundException("Không tìm thấy sản phẩm.");
        }
        return catalog.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Không tìm thấy sản phẩm với mã định danh đã chọn."));
    }

    @PreAuthorize("hasAnyRole('MANAGER', 'STAFF')")
    @Transactional(readOnly = true)
    public Optional<PetProduct> findBySku(String sku) {
        if (sku == null || sku.isBlank()) {
            return Optional.empty();
        }
        return catalog.findBySkuIgnoreCase(sku.trim());
    }

    /**
     * Kiểm tra điều kiện bán hàng của một sản phẩm (BR-02, BR-03).
     * Phương thức dùng chung cho TV2 ở luồng giỏ hàng và thanh toán.
     */
    public void validateProductForSale(PetProduct product) {
        if (product == null) {
            throw new CatalogValidationException("Không tìm thấy sản phẩm.");
        }
        if (!product.isActive()) {
            throw new CatalogValidationException("Sản phẩm đã ngừng kinh doanh: " + product.getName());
        }
        if (product.isExpired(LocalDate.now())) {
            throw new CatalogValidationException("Sản phẩm đã hết hạn sử dụng: " + product.getName());
        }
    }

    /**
     * FR-04: Thêm mới sản phẩm đồ dùng thú cưng và khởi tạo bản ghi tồn kho bằng 0.
     */
    @PreAuthorize("hasRole('MANAGER')")
    @Transactional
    public PetProduct createProduct(ProductForm form) {
        validateForm(form, null);
        String normalizedSku = form.getSku().trim().toUpperCase(Locale.ROOT);
        PetProduct product = new PetProduct(
                normalizedSku,
                form.getName().trim(),
                Money.of(form.getPriceVnd(), CURRENCY_VND),
                form.getProductCategory(),
                form.getPetType(),
                form.getWeightGrams(),
                form.getExpiryDate(),
                form.getDescription()
        );
        PetProduct saved = catalog.save(product);
        if (inventory.findByProduct(saved).isEmpty()) {
            inventory.save(new UniqueInventoryItem(saved, Quantity.of(0)));
        }
        return saved;
    }

    /**
     * FR-04: Cập nhật thông tin sản phẩm (không làm ảnh hưởng đơn giá trong đơn hàng cũ — BR-08).
     */
    @PreAuthorize("hasRole('MANAGER')")
    @Transactional
    public PetProduct updateProduct(String rawId, ProductForm form) {
        PetProduct existing = getById(rawId);
        validateForm(form, existing.getId());
        existing.updateDetails(
                form.getSku().trim().toUpperCase(Locale.ROOT),
                form.getName().trim(),
                Money.of(form.getPriceVnd(), CURRENCY_VND),
                form.getProductCategory(),
                form.getPetType(),
                form.getWeightGrams(),
                form.getExpiryDate(),
                form.getDescription()
        );
        return catalog.save(existing);
    }

    /**
     * FR-04 & BR-08: Ngừng kinh doanh sản phẩm (xóa mềm active = false, bảo toàn lịch sử đơn hàng).
     */
    @PreAuthorize("hasRole('MANAGER')")
    @Transactional
    public PetProduct discontinueProduct(String rawId) {
        PetProduct product = getById(rawId);
        product.discontinue();
        return catalog.save(product);
    }

    /**
     * FR-04: Mở bán lại sản phẩm đã ngừng kinh doanh.
     */
    @PreAuthorize("hasRole('MANAGER')")
    @Transactional
    public PetProduct reactivateProduct(String rawId) {
        PetProduct product = getById(rawId);
        product.reactivate();
        return catalog.save(product);
    }

    private void validateForm(ProductForm form, ProductIdentifier editingId) {
        if (form == null) {
            throw new CatalogValidationException("Dữ liệu sản phẩm không hợp lệ.");
        }
        if (form.getSku() == null || form.getSku().isBlank()) {
            throw new CatalogValidationException("Mã SKU không được để trống.");
        }
        String normalizedSku = form.getSku().trim().toUpperCase(Locale.ROOT);
        if (normalizedSku.length() > 50) {
            throw new CatalogValidationException("Mã SKU không được vượt quá 50 ký tự.");
        }
        Optional<PetProduct> duplicated = catalog.findBySkuIgnoreCase(normalizedSku);
        if (duplicated.isPresent() && (editingId == null || !duplicated.get().getId().equals(editingId))) {
            throw new CatalogValidationException("Mã SKU '" + normalizedSku + "' đã tồn tại trong hệ thống.");
        }

        if (form.getName() == null || form.getName().isBlank()) {
            throw new CatalogValidationException("Tên sản phẩm không được để trống.");
        }
        if (form.getPriceVnd() == null || form.getPriceVnd() <= 0) {
            throw new CatalogValidationException("Giá bán phải là số nguyên dương lớn hơn 0.");
        }
        if (form.getProductCategory() == null) {
            throw new CatalogValidationException("Vui lòng chọn nhóm sản phẩm.");
        }
        if (form.getPetType() == null) {
            throw new CatalogValidationException("Vui lòng chọn loại thú cưng.");
        }
        if (form.getWeightGrams() != null && form.getWeightGrams() <= 0) {
            throw new CatalogValidationException("Khối lượng tịnh (gram) phải lớn hơn 0.");
        }
        if (form.getProductCategory() == ProductCategory.FOOD && form.getExpiryDate() == null) {
            throw new CatalogValidationException("Sản phẩm nhóm Thức ăn bắt buộc phải có hạn sử dụng.");
        }
    }

    private static Boolean parseStatusFilter(String statusFilter) {
        if (statusFilter == null || statusFilter.isBlank() || "ALL".equalsIgnoreCase(statusFilter.trim())) {
            return null;
        }
        if ("ACTIVE".equalsIgnoreCase(statusFilter.trim())) {
            return Boolean.TRUE;
        }
        if ("INACTIVE".equalsIgnoreCase(statusFilter.trim())) {
            return Boolean.FALSE;
        }
        return null;
    }
}

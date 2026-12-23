package org.example.inventory;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import org.example.account.CurrentUserService;
import org.example.catalog.CatalogValidationException;
import org.example.catalog.PetProduct;
import org.example.catalog.PetProductCatalog;
import org.salespointframework.catalog.Product;
import org.salespointframework.catalog.Product.ProductIdentifier;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.order.Cart;
import org.salespointframework.order.CartItem;
import org.salespointframework.quantity.Quantity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Dịch vụ quản lý tồn kho và nhập hàng (FR-05, FR-06, BR-01, BR-05, BR-06, BR-12).
 * Tái sử dụng {@link UniqueInventory} của Salespoint và ghi nhận phiếu nhập {@link StockReceipt}.
 */
@Service
public class InventoryService {
    private final UniqueInventory<UniqueInventoryItem> inventory;
    private final PetProductCatalog catalog;
    private final StockReceiptRepository stockReceiptRepository;
    private final CurrentUserService currentUserService;

    public InventoryService(
            UniqueInventory<UniqueInventoryItem> inventory,
            PetProductCatalog catalog,
            StockReceiptRepository stockReceiptRepository,
            CurrentUserService currentUserService) {
        this.inventory = inventory;
        this.catalog = catalog;
        this.stockReceiptRepository = stockReceiptRepository;
        this.currentUserService = currentUserService;
    }

    /**
     * Trả về số lượng tồn kho Salespoint của một sản phẩm (0 nếu chưa có bản ghi tồn).
     */
    @Transactional(readOnly = true)
    public Quantity getAvailableQuantity(Product product) {
        if (product == null) {
            return Quantity.of(0);
        }
        return inventory.findByProduct(product)
                .map(UniqueInventoryItem::getQuantity)
                .orElse(Quantity.of(0));
    }

    @Transactional(readOnly = true)
    public int getAvailableCount(Product product) {
        return getAvailableQuantity(product).getAmount().intValueExact();
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public Optional<PetProduct> lockProductForStockUpdate(ProductIdentifier id) {
        return catalog.findForStockUpdate(id);
    }

    @Transactional(readOnly = true)
    public Map<String, Integer> getStockByProductId() {
        Map<String, Integer> result = new HashMap<>();
        for (UniqueInventoryItem item : inventory.findAll()) {
            if (item.getProduct() != null && item.getProduct().getId() != null) {
                result.put(item.getProduct().getId().toString(), item.getQuantity().getAmount().intValueExact());
            }
        }
        return result;
    }

    /**
     * FR-05: Lấy danh sách tồn kho hiện tại, hỗ trợ tìm kiếm theo mã SKU hoặc tên sản phẩm.
     */
    @PreAuthorize("hasAnyRole('MANAGER', 'STAFF')")
    @Transactional(readOnly = true)
    public List<InventoryItemView> getInventoryViews(String keyword) {
        Map<String, Integer> stockMap = getStockByProductId();
        LocalDate today = LocalDate.now();
        String kw = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);

        return catalog.findAll().stream()
                .sorted(Comparator.comparing(PetProduct::getSku, String.CASE_INSENSITIVE_ORDER))
                .map(p -> InventoryItemView.from(p, stockMap.getOrDefault(p.getId().toString(), 0), today))
                .filter(v -> kw.isEmpty()
                        || v.sku().toLowerCase(Locale.ROOT).contains(kw)
                        || v.name().toLowerCase(Locale.ROOT).contains(kw))
                .toList();
    }

    @PreAuthorize("hasAnyRole('MANAGER', 'STAFF')")
    @Transactional(readOnly = true)
    public List<StockReceipt> getAllReceipts() {
        return stockReceiptRepository.findAllByOrderByCreatedAtDescIdDesc();
    }

    @PreAuthorize("hasAnyRole('MANAGER', 'STAFF')")
    @Transactional(readOnly = true)
    public List<StockReceipt> getReceiptsForProduct(String productId) {
        if (productId == null || productId.isBlank()) {
            return List.of();
        }
        return stockReceiptRepository.findByProductIdOrderByCreatedAtDescIdDesc(productId);
    }

    /**
     * FR-06 & BR-01 & BR-12: Ghi nhận nhập thêm hàng, cập nhật {@link UniqueInventory}
     * và lưu phiếu nhập {@link StockReceipt} trong cùng một giao dịch.
     */
    @PreAuthorize("hasRole('MANAGER')")
    @Transactional
    public StockReceipt restock(String rawProductId, Integer quantityToAdd, String note) {
        if (rawProductId == null || rawProductId.isBlank()) {
            throw new InventoryValidationException("Vui lòng chọn sản phẩm cần nhập kho.");
        }
        if (quantityToAdd == null || quantityToAdd <= 0) {
            throw new InventoryValidationException("Số lượng nhập kho phải là số nguyên dương lớn hơn 0.");
        }

        PetProduct product = catalog.findForStockUpdate(ProductIdentifier.of(rawProductId.trim()))
                .orElseThrow(() -> new InventoryValidationException("Không tìm thấy sản phẩm cần nhập kho."));

        UniqueInventoryItem item = inventory.findByProduct(product)
                .orElseGet(() -> new UniqueInventoryItem(product, Quantity.of(0)));
        inventory.save(item.increaseQuantity(Quantity.of(quantityToAdd)));

        String managerUsername = currentUserService.requireCurrentUser().getUsername();
        StockReceipt receipt = new StockReceipt(
                product.getId().toString(),
                product.getSku(),
                product.getName(),
                quantityToAdd,
                managerUsername,
                LocalDateTime.now(),
                note
        );
        return stockReceiptRepository.save(receipt);
    }

    /**
     * BR-02, BR-03, BR-05, BR-06: Kiểm tra điều kiện bán và tồn kho toàn bộ giỏ hàng trước khi chốt đơn.
     * Phương thức dùng chung cho TV2 ở luồng thanh toán.
     */
    @Transactional(readOnly = true)
    public void validateStockForCart(Cart cart) {
        if (cart == null || cart.isEmpty()) {
            throw new IllegalStateException("Giỏ hàng đang trống.");
        }
        LocalDate today = LocalDate.now();
        for (CartItem cartItem : cart) {
            Product product = cartItem.getProduct();
            String sku = null;
            if (product instanceof PetProduct petProduct) {
                sku = petProduct.getSku();
                if (!petProduct.isActive()) {
                    throw new CatalogValidationException("Sản phẩm đã ngừng kinh doanh: " + petProduct.getName());
                }
                if (petProduct.isExpired(today)) {
                    throw new CatalogValidationException("Sản phẩm đã hết hạn sử dụng: " + petProduct.getName());
                }
            }
            int requested = cartItem.getQuantity().getAmount().intValueExact();
            if (requested <= 0) {
                throw new InventoryValidationException("Số lượng sản phẩm trong giỏ phải lớn hơn 0.");
            }
            int available = getAvailableCount(product);
            if (requested > available) {
                throw new InsufficientStockException(product.getName(), sku, available, requested);
            }
        }
    }
}

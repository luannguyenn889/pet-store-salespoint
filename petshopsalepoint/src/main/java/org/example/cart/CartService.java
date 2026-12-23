package org.example.cart;

import java.time.LocalDate;
import java.util.List;

import org.example.catalog.CatalogService;
import org.example.catalog.PetProduct;
import org.example.catalog.PetType;
import org.example.inventory.InventoryService;
import org.salespointframework.catalog.Catalog;
import org.salespointframework.catalog.Product;
import org.salespointframework.catalog.Product.ProductIdentifier;
import org.salespointframework.order.Cart;
import org.salespointframework.order.CartItem;
import org.salespointframework.quantity.Quantity;
import org.springframework.stereotype.Service;

@Service
public class CartService {
    public static final String CATEGORY_DISCONTINUED = "DISCONTINUED";
    public static final String CATEGORY_EXPIRED = "EXPIRED";

    private final Catalog<Product> catalog;
    private final CatalogService catalogService;

    private final InventoryService inventoryService;

    public CartService(Catalog<Product> catalog, CatalogService catalogService, InventoryService inventoryService) {
        this.catalog = catalog;
        this.catalogService = catalogService;
        this.inventoryService = inventoryService;
    }

    public List<Product> listProducts() {
        return catalog.findAll().toList();
    }

    public List<PetProduct> searchProducts(String keyword, PetType petType) {
        return catalogService.searchProducts(keyword, null, petType, null);
    }

    public boolean isDiscontinued(Product product) {
        if (product instanceof PetProduct petProduct) {
            return !petProduct.isActive();
        }
        return product.getCategories().stream()
                .anyMatch(CATEGORY_DISCONTINUED::equalsIgnoreCase);
    }

    public boolean isExpired(Product product) {
        if (product instanceof PetProduct petProduct) {
            return petProduct.isExpired(LocalDate.now());
        }
        return product.getCategories().stream()
                .anyMatch(CATEGORY_EXPIRED::equalsIgnoreCase);
    }

    public int parsePositiveInteger(String rawQuantity) {
        if (rawQuantity == null || rawQuantity.isBlank()) {
            throw new CartValidationException("Số lượng phải là số nguyên dương lớn hơn 0.");
        }
        String trimmed = rawQuantity.trim();
        if (!trimmed.matches("\\d+")) {
            throw new CartValidationException("Số lượng phải là số nguyên dương lớn hơn 0.");
        }
        int parsed;
        try {
            parsed = Integer.parseInt(trimmed);
        } catch (NumberFormatException ex) {
            throw new CartValidationException("Số lượng vượt quá giới hạn cho phép.");
        }
        if (parsed <= 0) {
            throw new CartValidationException("Số lượng phải là số nguyên dương lớn hơn 0.");
        }
        return parsed;
    }

    public CartItem addItem(Cart cart, ProductIdentifier productId, String rawQuantity) {
        int quantity = parsePositiveInteger(rawQuantity);
        Product product = catalog.findById(productId)
                .orElseThrow(() -> new CartValidationException("Không tìm thấy sản phẩm."));

        if (isDiscontinued(product)) {
            throw new CartValidationException("Sản phẩm đã ngừng kinh doanh: " + product.getName());
        }
        if (isExpired(product)) {
            throw new CartValidationException("Sản phẩm đã hết hạn sử dụng: " + product.getName());
        }

        if (inventoryService.getAvailableCount(product) <= 0) {
            throw new CartValidationException("Sản phẩm đã hết hàng: " + product.getName());
        }

        return cart.addOrUpdateItem(product, Quantity.of(quantity))
                .orElseThrow(() -> new CartValidationException("Không thể thêm sản phẩm vào giỏ hàng."));
    }

    public CartItem updateItemQuantity(Cart cart, String itemId, String rawQuantity) {
        int newQuantity = parsePositiveInteger(rawQuantity);
        CartItem existing = cart.getItem(itemId)
                .orElseThrow(() -> new CartValidationException("Không tìm thấy sản phẩm trong giỏ hàng."));

        Quantity target = Quantity.of(newQuantity);
        if (target.isEqualTo(existing.getQuantity())) {
            return existing;
        }
        Quantity delta = target.subtract(existing.getQuantity());
        return cart.addOrUpdateItem(existing.getProduct(), delta)
                .orElseThrow(() -> new CartValidationException("Không thể cập nhật số lượng trong giỏ hàng."));
    }

    public CartItem increaseQuantity(Cart cart, String itemId) {
        CartItem existing = cart.getItem(itemId)
                .orElseThrow(() -> new CartValidationException("Không tìm thấy sản phẩm trong giỏ hàng."));
        return cart.addOrUpdateItem(existing.getProduct(), Quantity.of(1))
                .orElseThrow(() -> new CartValidationException("Không thể tăng số lượng trong giỏ hàng."));
    }

    public CartItem decreaseQuantity(Cart cart, String itemId) {
        CartItem existing = cart.getItem(itemId)
                .orElseThrow(() -> new CartValidationException("Không tìm thấy sản phẩm trong giỏ hàng."));
        int currentQuantity = existing.getQuantity().getAmount().intValueExact();
        if (currentQuantity <= 1) {
            throw new CartValidationException("Số lượng tối thiểu là 1. Nhấn biểu tượng xóa để bỏ sản phẩm khỏi giỏ.");
        }
        return cart.addOrUpdateItem(existing.getProduct(), Quantity.of(-1))
                .orElseThrow(() -> new CartValidationException("Không thể giảm số lượng trong giỏ hàng."));
    }

    public void removeItem(Cart cart, String itemId) {
        if (cart.getItem(itemId).isEmpty()) {
            throw new CartValidationException("Không tìm thấy sản phẩm trong giỏ hàng.");
        }
        cart.removeItem(itemId);
    }

    public void clearCart(Cart cart) {
        cart.clear();
    }

    public List<CartItemView> toViewItems(Cart cart) {
        return cart.stream()
                .map(item -> {
                    long unitPrice = item.getProduct().getPrice().getNumber().longValueExact();
                    int quantity = item.getQuantity().getAmount().intValueExact();
                    long subtotal = item.getPrice().getNumber().longValueExact();
                    return new CartItemView(
                            item.getId(),
                            item.getProduct().getId().toString(),
                            item.getProductName(),
                            unitPrice,
                            quantity,
                            subtotal
                    );
                })
                .toList();
    }

    public int calculateTotalQuantity(Cart cart) {
        return cart.stream()
                .mapToInt(item -> item.getQuantity().getAmount().intValueExact())
                .sum();
    }

    public long calculateTotalVnd(Cart cart) {
        if (cart.isEmpty()) {
            return 0L;
        }
        return cart.getPrice().getNumber().longValueExact();
    }
}

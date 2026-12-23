package org.example.checkout;

import java.util.Comparator;

import org.example.cart.CartValidationException;
import org.example.catalog.CatalogValidationException;
import org.example.inventory.InventoryService;
import org.example.order.OrderService;
import org.example.order.PaymentType;
import org.salespointframework.order.Cart;
import org.salespointframework.order.CartItem;
import org.salespointframework.order.Order.OrderIdentifier;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CheckoutService {
    public record Receipt(String orderId, long totalVnd, String paymentLabel) {}

    private final InventoryService inventoryService;
    private final OrderService orderService;

    public CheckoutService(InventoryService inventoryService, OrderService orderService) {
        this.inventoryService = inventoryService;
        this.orderService = orderService;
    }

    @PreAuthorize("hasRole('STAFF')")
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Receipt checkout(Cart cart, PaymentType paymentType) {
        if (cart.isEmpty()) {
            throw new CartValidationException("Giỏ hàng đang trống, không thể thanh toán.");
        }
        if (paymentType == null) {
            throw new CartValidationException("Vui lòng chọn phương thức thanh toán.");
        }

        Cart currentCart = new Cart();
        // Khóa cùng một thứ tự khi nhiều giỏ có chung sản phẩm.
        var lines = cart.stream()
                .sorted(Comparator.comparing(item -> item.getProduct().getId().toString()))
                .toList();
        for (CartItem item : lines) {
            var product = inventoryService.lockProductForStockUpdate(item.getProduct().getId())
                    .orElseThrow(() -> new CatalogValidationException(
                            "Không tìm thấy sản phẩm: " + item.getProductName()));
            try {
                if (item.getQuantity().getAmount().intValueExact() > 0) {
                    currentCart.addOrUpdateItem(product, item.getQuantity());
                    continue;
                }
            } catch (ArithmeticException ignored) {
                // Số lẻ và số vượt giới hạn đều bị từ chối.
            }
            throw new CartValidationException("Số lượng phải là số nguyên dương hợp lệ.");
        }

        inventoryService.validateStockForCart(currentCart);
        long totalVnd = currentCart.getPrice().getNumber().longValueExact();
        // Salespoint trừ kho khi OrderService gọi completeOrder trong cùng transaction.
        OrderIdentifier orderId = orderService.createAndCompleteOrder(currentCart, paymentType);
        return new Receipt(orderId.toString(), totalVnd, paymentType.getLabel());
    }
}

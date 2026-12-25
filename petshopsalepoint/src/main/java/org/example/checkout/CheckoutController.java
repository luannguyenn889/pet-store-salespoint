package org.example.checkout;

import java.util.Locale;

import jakarta.servlet.http.HttpSession;
import org.example.cart.CartValidationException;
import org.example.catalog.CatalogValidationException;
import org.example.inventory.InsufficientStockException;
import org.example.inventory.InventoryValidationException;
import org.example.order.PaymentType;
import org.salespointframework.order.Cart;
import org.salespointframework.order.OrderCompletionFailure;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.TransactionException;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttributes;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@SessionAttributes("cart")
@PreAuthorize("hasRole('STAFF')")
public class CheckoutController {
    private static final Logger LOG = LoggerFactory.getLogger(CheckoutController.class);
    private final CheckoutService checkoutService;
    private final CartPaymentSelection paymentSelection;

    public CheckoutController(CheckoutService checkoutService, CartPaymentSelection paymentSelection) {
        this.checkoutService = checkoutService;
        this.paymentSelection = paymentSelection;
    }

    @ModelAttribute("cart")
    Cart initializeCart() {
        return new Cart();
    }

    @PostMapping("/checkout")
    String checkout(@ModelAttribute(value = "cart", binding = false) Cart cart,
                    HttpSession session,
                    @RequestParam(value = "paymentType", required = false) String rawPaymentType,
                    RedirectAttributes redirect) {
        try {
            PaymentType paymentType = parsePaymentType(rawPaymentType);
            paymentSelection.select(paymentType);
            var receipt = checkoutService.checkout(cart, paymentType);
            // Proxy transaction đã commit trước khi xóa giỏ trong phiên.
            cart.clear();
            session.removeAttribute("cartCreated");
            paymentSelection.reset();
            redirect.addFlashAttribute("receipt", receipt);
        } catch (CartValidationException | CatalogValidationException
                 | InsufficientStockException | InventoryValidationException ex) {
            redirect.addFlashAttribute("errorMessage", ex.getMessage());
        } catch (OrderCompletionFailure | DataAccessException | TransactionException | IllegalStateException ex) {
            LOG.warn("Không thể hoàn tất thanh toán", ex);
            redirect.addFlashAttribute("errorMessage",
                    "Không thể hoàn tất thanh toán. Giỏ hàng vẫn được giữ để thử lại.");
        }
        return "redirect:/cart";
    }

    private static PaymentType parsePaymentType(String rawPaymentType) {
        if (rawPaymentType == null || rawPaymentType.isBlank()) {
            throw new CartValidationException("Vui lòng chọn phương thức thanh toán.");
        }
        try {
            return PaymentType.valueOf(rawPaymentType.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new CartValidationException("Phương thức thanh toán không hợp lệ.");
        }
    }
}

package org.example.cart;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpSession;
import org.salespointframework.catalog.Product;
import org.salespointframework.catalog.Product.ProductIdentifier;
import org.salespointframework.order.Cart;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttributes;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/cart")
@SessionAttributes("cart")
@PreAuthorize("hasRole('STAFF')")
public class CartController {
    static final String SESSION_CART_CREATED = "cartCreated";

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @ModelAttribute("cart")
    Cart initializeCart() {
        return new Cart();
    }

    @GetMapping
    String viewCart(@ModelAttribute("cart") Cart cart, HttpSession session, Model model) {
        List<Product> products = cartService.listProducts();
        Map<String, String> statusMap = new HashMap<>();
        for (Product product : products) {
            String key = product.getId().toString();
            if (cartService.isDiscontinued(product)) {
                statusMap.put(key, "DISCONTINUED");
            } else if (cartService.isExpired(product)) {
                statusMap.put(key, "EXPIRED");
            } else {
                statusMap.put(key, "ACTIVE");
            }
        }

        boolean cartCreated = Boolean.TRUE.equals(session.getAttribute(SESSION_CART_CREATED));
        model.addAttribute("cartCreated", cartCreated);
        model.addAttribute("products", products);
        model.addAttribute("statusMap", statusMap);
        model.addAttribute("cartItems", cartService.toViewItems(cart));
        model.addAttribute("totalQuantity", cartService.calculateTotalQuantity(cart));
        model.addAttribute("totalVnd", cartService.calculateTotalVnd(cart));
        return "cart";
    }

    @PostMapping("/create")
    String createCart(@ModelAttribute("cart") Cart cart,
                      HttpSession session,
                      RedirectAttributes redirectAttributes) {
        cartService.clearCart(cart);
        session.setAttribute(SESSION_CART_CREATED, true);
        redirectAttributes.addFlashAttribute("successMessage", "Đã tạo giỏ hàng mới cho lượt bán hiện tại.");
        return "redirect:/cart";
    }

    @PostMapping("/add")
    String addItem(@ModelAttribute("cart") Cart cart,
                   HttpSession session,
                   @RequestParam("productId") String rawProductId,
                   @RequestParam(value = "quantity", required = false) String rawQuantity,
                   RedirectAttributes redirectAttributes) {
        try {
            var item = cartService.addItem(cart, ProductIdentifier.of(rawProductId), rawQuantity);
            if (!Boolean.TRUE.equals(session.getAttribute(SESSION_CART_CREATED))) {
                session.setAttribute(SESSION_CART_CREATED, true);
            }
            redirectAttributes.addFlashAttribute("successMessage",
                    "Đã thêm \"" + item.getProductName() + "\" vào giỏ hàng.");
        } catch (CartValidationException | IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/cart";
    }

    @PostMapping("/increase")
    String increaseQuantity(@ModelAttribute("cart") Cart cart,
                            @RequestParam("itemId") String itemId,
                            RedirectAttributes redirectAttributes) {
        try {
            var item = cartService.increaseQuantity(cart, itemId);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Đã tăng số lượng cho \"" + item.getProductName() + "\".");
        } catch (CartValidationException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/cart";
    }

    @PostMapping("/decrease")
    String decreaseQuantity(@ModelAttribute("cart") Cart cart,
                            @RequestParam("itemId") String itemId,
                            RedirectAttributes redirectAttributes) {
        try {
            var item = cartService.decreaseQuantity(cart, itemId);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Đã giảm số lượng cho \"" + item.getProductName() + "\".");
        } catch (CartValidationException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/cart";
    }

    @PostMapping("/update")
    String updateQuantity(@ModelAttribute("cart") Cart cart,
                          @RequestParam("itemId") String itemId,
                          @RequestParam("quantity") String rawQuantity,
                          RedirectAttributes redirectAttributes) {
        try {
            var item = cartService.updateItemQuantity(cart, itemId, rawQuantity);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Đã cập nhật số lượng cho \"" + item.getProductName() + "\".");
        } catch (CartValidationException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/cart";
    }

    @PostMapping("/remove")
    String removeItem(@ModelAttribute("cart") Cart cart,
                      @RequestParam("itemId") String itemId,
                      RedirectAttributes redirectAttributes) {
        try {
            cartService.removeItem(cart, itemId);
            redirectAttributes.addFlashAttribute("successMessage", "Đã xóa sản phẩm khỏi giỏ hàng.");
        } catch (CartValidationException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/cart";
    }

    @PostMapping("/clear")
    String clearCart(@ModelAttribute("cart") Cart cart, RedirectAttributes redirectAttributes) {
        cartService.clearCart(cart);
        redirectAttributes.addFlashAttribute("successMessage", "Đã làm trống giỏ hàng.");
        return "redirect:/cart";
    }
}

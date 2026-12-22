package org.example.account;

import java.security.Principal;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.HandlerMapping;

@Controller
class AccountController {
    private final CurrentUserService users;

    AccountController(CurrentUserService users) {
        this.users = users;
    }

    @GetMapping("/login")
    String login(Principal principal) {
        return principal == null ? "login" : "redirect:/";
    }

    @GetMapping("/")
    String home(Model model) {
        model.addAttribute("username", users.requireCurrentUser().getUsername());
        return "index";
    }

    // Replace each preview mapping when its business controller is integrated.
    private static final Map<String, String> PREVIEWS = Map.of(
            "/products", "Danh mục sản phẩm",
            "/products/new", "Thêm sản phẩm",
            "/inventory", "Tồn kho",
            "/inventory/restock", "Nhập hàng",
            "/cart", "Giỏ hàng",
            "/orders", "Lịch sử đơn hàng");

    @GetMapping({"/products", "/products/new", "/inventory", "/inventory/restock", "/cart", "/orders"})
    String preview(HttpServletRequest request, Model model) {
        model.addAttribute("title", PREVIEWS.get(request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE)));
        return "preview";
    }
}

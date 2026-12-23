package org.example.account;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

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

    @GetMapping("/cart")
    String preview(Model model) {
        model.addAttribute("title", "Giỏ hàng");
        return "preview";
    }
}

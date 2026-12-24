package org.example.account;

import java.security.Principal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;

import org.example.inventory.InventoryItemView;
import org.example.inventory.InventoryService;
import org.example.order.OrderService;
import org.example.order.OrderViews.OrderDashboardSummary;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
class AccountController {
    private static final DateTimeFormatter TODAY_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final CurrentUserService users;
    private final InventoryService inventoryService;
    private final OrderService orderService;

    AccountController(CurrentUserService users, InventoryService inventoryService, OrderService orderService) {
        this.users = users;
        this.inventoryService = inventoryService;
        this.orderService = orderService;
    }

    @GetMapping("/login")
    String login(Principal principal) {
        return principal == null ? "login" : "redirect:/";
    }

    @GetMapping("/")
    String home(Model model) {
        LocalDate today = LocalDate.now();
        List<InventoryItemView> items = inventoryService.getInventoryViews(null);
        List<InventoryItemView> activeItems = items.stream()
                .filter(InventoryItemView::active)
                .toList();

        long outOfStockCount = activeItems.stream().filter(InventoryItemView::isOutOfStock).count();
        long lowStockCount = activeItems.stream().filter(InventoryItemView::isLowStock).count();
        long expiredCount = activeItems.stream().filter(InventoryItemView::expired).count();
        long expiringSoonCount = activeItems.stream()
                .filter(v -> !v.expired()
                        && v.expiryDate() != null
                        && !v.expiryDate().isAfter(today.plusDays(15)))
                .count();

        List<InventoryItemView> restockSuggestions = activeItems.stream()
                .filter(v -> v.isOutOfStock() || v.isLowStock())
                .sorted(Comparator.comparingInt(InventoryItemView::quantity))
                .limit(5)
                .toList();

        OrderDashboardSummary orderSummary = orderService.getDashboardSummary();

        model.addAttribute("username", users.requireCurrentUser().getUsername());
        model.addAttribute("todayFormatted", today.format(TODAY_FORMAT));
        model.addAttribute("activeProductCount", activeItems.size());
        model.addAttribute("outOfStockCount", outOfStockCount);
        model.addAttribute("lowStockCount", lowStockCount);
        model.addAttribute("lowOrOutCount", outOfStockCount + lowStockCount);
        model.addAttribute("expiredCount", expiredCount);
        model.addAttribute("expiringSoonCount", expiringSoonCount);
        model.addAttribute("expiryAlertCount", expiredCount + expiringSoonCount);
        model.addAttribute("restockSuggestions", restockSuggestions);
        model.addAttribute("orderSummary", orderSummary);
        return "index";
    }
}

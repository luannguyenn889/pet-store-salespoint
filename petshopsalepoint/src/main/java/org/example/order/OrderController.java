package org.example.order;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/orders")
@PreAuthorize("hasAnyRole('MANAGER', 'STAFF')")
class OrderController {
    private final OrderService orderService;

    OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    String list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false, defaultValue = "ALL") String payment,
            Model model) {
        model.addAttribute("orders", orderService.findVisibleOrders(keyword, payment));
        model.addAttribute("keyword", keyword == null ? "" : keyword);
        model.addAttribute("payment", payment == null ? "ALL" : payment);
        model.addAttribute("paymentTypes", PaymentType.values());
        return "orders/list";
    }

    @GetMapping("/{id}")
    String detail(@PathVariable String id, Model model) {
        model.addAttribute("order", orderService.getVisibleOrder(id));
        return "orders/detail";
    }
}

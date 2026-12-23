package org.example.inventory;

import java.util.List;

import org.example.catalog.CatalogService;
import org.example.catalog.PetProduct;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller xử lý xem tồn kho (FR-05) và nhập thêm hàng (FR-06).
 */
@Controller
@RequestMapping("/inventory")
public class InventoryController {
    private final InventoryService inventoryService;
    private final CatalogService catalogService;

    public InventoryController(InventoryService inventoryService, CatalogService catalogService) {
        this.inventoryService = inventoryService;
        this.catalogService = catalogService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('MANAGER', 'STAFF')")
    public String listInventory(
            @RequestParam(name = "keyword", required = false) String keyword,
            @RequestParam(name = "tab", required = false, defaultValue = "stock") String tab,
            Model model) {
        List<InventoryItemView> items = inventoryService.getInventoryViews(keyword);
        List<StockReceipt> receipts = inventoryService.getAllReceipts();

        model.addAttribute("items", items);
        model.addAttribute("receipts", receipts);
        model.addAttribute("keyword", keyword == null ? "" : keyword.trim());
        model.addAttribute("activeTab", "history".equalsIgnoreCase(tab) ? "history" : "stock");
        return "inventory/list";
    }

    @GetMapping("/restock")
    @PreAuthorize("hasRole('MANAGER')")
    public String showRestockForm(
            @RequestParam(name = "productId", required = false) String productId,
            Model model) {
        List<PetProduct> products = catalogService.findAllProducts();
        model.addAttribute("products", products);
        model.addAttribute("stockMap", inventoryService.getStockByProductId());
        model.addAttribute("selectedProductId", productId);
        model.addAttribute("recentReceipts", inventoryService.getAllReceipts());
        return "inventory/restock";
    }

    @PostMapping("/restock")
    @PreAuthorize("hasRole('MANAGER')")
    public String restock(
            @RequestParam(name = "productId", required = false) String productId,
            @RequestParam(name = "quantity", required = false) Integer quantity,
            @RequestParam(name = "note", required = false) String note,
            RedirectAttributes redirectAttributes) {
        try {
            StockReceipt receipt = inventoryService.restock(productId, quantity, note);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Đã nhập thêm +" + receipt.getQuantityAdded() + " cho " + receipt.getProductName()
                            + " (" + receipt.getProductSku() + ") — Phiếu #PN-" + receipt.getId() + ".");
            return "redirect:/inventory";
        } catch (InventoryValidationException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            redirectAttributes.addFlashAttribute("selectedProductId", productId);
            return "redirect:/inventory/restock";
        }
    }
}

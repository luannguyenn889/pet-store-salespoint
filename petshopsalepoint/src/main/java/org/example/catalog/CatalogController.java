package org.example.catalog;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.example.inventory.InventoryService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller xử lý xem, tìm kiếm, lọc và quản lý danh mục sản phẩm thú cưng (FR-03, FR-04, EX-04).
 */
@Controller
@RequestMapping("/products")
public class CatalogController {
    private final CatalogService catalogService;
    private final InventoryService inventoryService;

    public CatalogController(CatalogService catalogService, InventoryService inventoryService) {
        this.catalogService = catalogService;
        this.inventoryService = inventoryService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('MANAGER', 'STAFF')")
    public String listProducts(
            @RequestParam(name = "keyword", required = false) String keyword,
            @RequestParam(name = "category", required = false) ProductCategory category,
            @RequestParam(name = "petType", required = false) PetType petType,
            @RequestParam(name = "status", required = false, defaultValue = "ALL") String status,
            Model model) {
        List<PetProduct> products = catalogService.searchProducts(keyword, category, petType, status);
        Map<String, Integer> stockMap = inventoryService.getStockByProductId();

        model.addAttribute("products", products);
        model.addAttribute("stockMap", stockMap);
        model.addAttribute("today", LocalDate.now());
        model.addAttribute("keyword", keyword == null ? "" : keyword.trim());
        model.addAttribute("selectedCategory", category);
        model.addAttribute("selectedPetType", petType);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("categories", ProductCategory.values());
        model.addAttribute("petTypes", PetType.values());
        return "products/list";
    }

    @GetMapping("/new")
    @PreAuthorize("hasRole('MANAGER')")
    public String showCreateForm(Model model) {
        if (!model.containsAttribute("productForm")) {
            model.addAttribute("productForm", new ProductForm());
        }
        populateFormOptions(model, false, null);
        return "products/form";
    }

    @PostMapping
    @PreAuthorize("hasRole('MANAGER')")
    public String createProduct(
            @ModelAttribute("productForm") ProductForm form,
            Model model,
            RedirectAttributes redirectAttributes) {
        try {
            PetProduct created = catalogService.createProduct(form);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Đã thêm sản phẩm mới: " + created.getName() + " (" + created.getSku() + ").");
            return "redirect:/products";
        } catch (CatalogValidationException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            populateFormOptions(model, false, null);
            return "products/form";
        }
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('MANAGER', 'STAFF')")
    public String viewProduct(@PathVariable("id") String id, Model model) {
        PetProduct product = catalogService.getById(id);
        int stock = inventoryService.getAvailableCount(product);
        model.addAttribute("product", product);
        model.addAttribute("stock", stock);
        model.addAttribute("today", LocalDate.now());
        model.addAttribute("receipts", inventoryService.getReceiptsForProduct(product.getId().toString()));
        return "products/detail";
    }

    @GetMapping("/{id}/edit")
    @PreAuthorize("hasRole('MANAGER')")
    public String showEditForm(@PathVariable("id") String id, Model model) {
        PetProduct product = catalogService.getById(id);
        model.addAttribute("productForm", ProductForm.from(product));
        populateFormOptions(model, true, product.getId().toString());
        return "products/form";
    }

    @PostMapping("/{id}/edit")
    @PreAuthorize("hasRole('MANAGER')")
    public String updateProduct(
            @PathVariable("id") String id,
            @ModelAttribute("productForm") ProductForm form,
            Model model,
            RedirectAttributes redirectAttributes) {
        try {
            PetProduct updated = catalogService.updateProduct(id, form);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Đã cập nhật sản phẩm: " + updated.getName() + " (" + updated.getSku() + ").");
            return "redirect:/products";
        } catch (CatalogValidationException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            populateFormOptions(model, true, id);
            return "products/form";
        }
    }

    @PostMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('MANAGER')")
    public String discontinueProduct(@PathVariable("id") String id, RedirectAttributes redirectAttributes) {
        PetProduct product = catalogService.discontinueProduct(id);
        redirectAttributes.addFlashAttribute("successMessage",
                "Đã chuyển sản phẩm " + product.getSku() + " sang trạng thái Ngừng kinh doanh (dữ liệu đơn cũ được giữ nguyên).");
        return "redirect:/products";
    }

    @PostMapping("/{id}/reactivate")
    @PreAuthorize("hasRole('MANAGER')")
    public String reactivateProduct(@PathVariable("id") String id, RedirectAttributes redirectAttributes) {
        PetProduct product = catalogService.reactivateProduct(id);
        redirectAttributes.addFlashAttribute("successMessage",
                "Đã mở bán lại sản phẩm " + product.getSku() + ".");
        return "redirect:/products";
    }

    private void populateFormOptions(Model model, boolean editMode, String productId) {
        model.addAttribute("editMode", editMode);
        model.addAttribute("productId", productId);
        model.addAttribute("categories", ProductCategory.values());
        model.addAttribute("petTypes", PetType.values());
    }
}

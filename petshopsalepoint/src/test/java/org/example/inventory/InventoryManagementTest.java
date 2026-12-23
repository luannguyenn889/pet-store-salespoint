package org.example.inventory;

import org.example.catalog.CatalogValidationException;
import org.example.catalog.PetProduct;
import org.example.catalog.PetProductCatalog;
import org.junit.jupiter.api.Test;
import org.salespointframework.order.Cart;
import org.salespointframework.quantity.Quantity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "demo.password=test-only-password")
@ActiveProfiles({"demo", "localdemo"})
@AutoConfigureMockMvc
@Transactional
class InventoryManagementTest {

    @Autowired MockMvc mvc;
    @Autowired PetProductCatalog petCatalog;
    @Autowired InventoryService inventoryService;
    @Autowired StockReceiptRepository stockReceiptRepository;

    private MockHttpSession login(String username, String role) throws Exception {
        return (MockHttpSession) mvc.perform(post("/login").with(csrf())
                        .param("username", username)
                        .param("password", "test-only-password"))
                .andExpect(authenticated().withUsername(username).withRoles(role))
                .andReturn().getRequest().getSession(false);
    }

    @Test
    void managerRestocksCat01From2To12AndSavesReceipt() throws Exception {
        MockHttpSession manager = login("manager", "MANAGER");
        PetProduct cat01 = petCatalog.findBySkuIgnoreCase("CAT-01").orElseThrow();
        assertThat(inventoryService.getAvailableCount(cat01)).isEqualTo(2);

        long receiptsBefore = stockReceiptRepository.count();

        // FR-05: Xem tồn kho
        mvc.perform(get("/inventory").session(manager))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("CAT-01")));

        // FR-06: Nhập thêm 10 gói
        mvc.perform(post("/inventory/restock").with(csrf()).session(manager)
                        .param("productId", cat01.getId().toString())
                        .param("quantity", "10")
                        .param("note", "Nhập lô kiểm thử tháng 12"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/inventory"));

        assertThat(inventoryService.getAvailableCount(cat01)).isEqualTo(12);
        assertThat(stockReceiptRepository.count()).isEqualTo(receiptsBefore + 1);

        StockReceipt latest = stockReceiptRepository.findAllByOrderByCreatedAtDescIdDesc().getFirst();
        assertThat(latest.getProductSku()).isEqualTo("CAT-01");
        assertThat(latest.getQuantityAdded()).isEqualTo(10);
        assertThat(latest.getPerformedBy()).isEqualTo("manager");
        assertThat(latest.getNote()).isEqualTo("Nhập lô kiểm thử tháng 12");
    }

    @Test
    void negativeOrZeroRestockQuantityIsRejectedAndLeavesStockUnchanged() throws Exception {
        MockHttpSession manager = login("manager", "MANAGER");
        PetProduct cat01 = petCatalog.findBySkuIgnoreCase("CAT-01").orElseThrow();
        int stockBefore = inventoryService.getAvailableCount(cat01);
        long receiptsBefore = stockReceiptRepository.count();

        for (String badQty : new String[]{"0", "-5"}) {
            mvc.perform(post("/inventory/restock").with(csrf()).session(manager)
                            .param("productId", cat01.getId().toString())
                            .param("quantity", badQty)
                            .param("note", "Số lượng không hợp lệ"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/inventory/restock"));
        }

        assertThat(inventoryService.getAvailableCount(cat01)).isEqualTo(stockBefore);
        assertThat(stockReceiptRepository.count()).isEqualTo(receiptsBefore);
    }

    @Test
    void staffCanViewInventoryButCannotRestock() throws Exception {
        MockHttpSession staff = login("staff", "STAFF");
        PetProduct cat01 = petCatalog.findBySkuIgnoreCase("CAT-01").orElseThrow();
        int stockBefore = inventoryService.getAvailableCount(cat01);

        mvc.perform(get("/inventory").session(staff))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("CAT-01")));

        mvc.perform(get("/inventory/restock").session(staff)).andExpect(status().isForbidden());
        mvc.perform(post("/inventory/restock").with(csrf()).session(staff)
                        .param("productId", cat01.getId().toString())
                        .param("quantity", "10"))
                .andExpect(status().isForbidden());

        assertThat(inventoryService.getAvailableCount(cat01)).isEqualTo(stockBefore);
    }

    @Test
    void validateStockForCartEnforcesStockActiveAndExpiryRules() {
        PetProduct cat01 = petCatalog.findBySkuIgnoreCase("CAT-01").orElseThrow(); // tồn 2
        PetProduct expired = petCatalog.findBySkuIgnoreCase("CAT-EXP-01").orElseThrow();
        PetProduct discontinued = petCatalog.findBySkuIgnoreCase("ACC-BIRD-01").orElseThrow();

        // Đủ tồn kho -> hợp lệ
        Cart validCart = new Cart();
        validCart.addOrUpdateItem(cat01, Quantity.of(2));
        assertThatCode(() -> inventoryService.validateStockForCart(validCart)).doesNotThrowAnyException();

        // Vượt tồn kho (BR-05, BR-06) -> ném InsufficientStockException
        Cart overCart = new Cart();
        overCart.addOrUpdateItem(cat01, Quantity.of(10));
        assertThatThrownBy(() -> inventoryService.validateStockForCart(overCart))
                .isInstanceOf(InsufficientStockException.class)
                .hasMessageContaining("CAT-01")
                .hasMessageContaining("2")
                .hasMessageContaining("10");

        // Sản phẩm hết hạn (BR-03) -> từ chối
        Cart expiredCart = new Cart();
        expiredCart.addOrUpdateItem(expired, Quantity.of(1));
        assertThatThrownBy(() -> inventoryService.validateStockForCart(expiredCart))
                .isInstanceOf(CatalogValidationException.class)
                .hasMessageContaining("hết hạn");

        // Sản phẩm ngừng kinh doanh (BR-02) -> từ chối
        Cart discontinuedCart = new Cart();
        discontinuedCart.addOrUpdateItem(discontinued, Quantity.of(1));
        assertThatThrownBy(() -> inventoryService.validateStockForCart(discontinuedCart))
                .isInstanceOf(CatalogValidationException.class)
                .hasMessageContaining("ngừng kinh doanh");
    }
}

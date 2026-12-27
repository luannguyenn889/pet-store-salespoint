package org.example.catalog;

import java.time.LocalDate;

import org.example.inventory.InventoryService;
import org.junit.jupiter.api.Test;
import org.salespointframework.catalog.Catalog;
import org.salespointframework.catalog.Product;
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
import static org.hamcrest.Matchers.not;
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
class CatalogManagementTest {

    @Autowired MockMvc mvc;
    @Autowired PetProductCatalog petCatalog;
    @Autowired Catalog<Product> salespointCatalog;
    @Autowired CatalogService catalogService;
    @Autowired InventoryService inventoryService;

    private MockHttpSession login(String username, String role) throws Exception {
        return (MockHttpSession) mvc.perform(post("/login").with(csrf())
                        .param("username", username)
                        .param("password", "test-only-password"))
                .andExpect(authenticated().withUsername(username).withRoles(role))
                .andReturn().getRequest().getSession(false);
    }

    @Test
    void bothRolesCanSearchBySkuAndNameAndFilterByPetTypeAndCategory() throws Exception {
        MockHttpSession staff = login("staff", "STAFF");
        MockHttpSession manager = login("manager", "MANAGER");

        // FR-03: Tìm theo SKU
        mvc.perform(get("/products").param("keyword", "CAT-01").session(staff))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("CAT-01")))
                .andExpect(content().string(containsString("Royal Canin Indoor")))
                .andExpect(content().string(not(containsString("DOG-01"))));

        // FR-03: Không có kết quả
        mvc.perform(get("/products").param("keyword", "KHONG-TON-TAI").session(manager))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Không tìm thấy sản phẩm")));

        // EX-04: Lọc theo loại thú cưng Mèo + nhóm Thức ăn
        mvc.perform(get("/products")
                        .param("petType", "CAT")
                        .param("category", "FOOD")
                        .session(staff))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("CAT-01")))
                .andExpect(content().string(not(containsString("TOY-CAT-01"))))
                .andExpect(content().string(not(containsString("DOG-01"))));

        // Xem trang chi tiết sản phẩm
        PetProduct cat01 = petCatalog.findBySkuIgnoreCase("CAT-01").orElseThrow();
        mvc.perform(get("/products/" + cat01.getId()).session(staff))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("CAT-01")))
                .andExpect(content().string(containsString("50.000")));
    }

    @Test
    void managerCanCreateUpdateAndDiscontinueProductWithoutDeletingIt() throws Exception {
        MockHttpSession manager = login("manager", "MANAGER");

        // FR-04: Thêm sản phẩm mới
        mvc.perform(post("/products").with(csrf()).session(manager)
                        .param("sku", "cat-99")
                        .param("name", "Súp thưởng mèo Ciao")
                        .param("priceVnd", "35000")
                        .param("productCategory", "FOOD")
                        .param("petType", "CAT")
                        .param("weightGrams", "56")
                        .param("expiryDate", LocalDate.now().plusMonths(10).toString())
                        .param("description", "Súp thưởng vị cá ngừ"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/products"));

        PetProduct created = petCatalog.findBySkuIgnoreCase("CAT-99").orElseThrow();
        assertThat(created.getSku()).isEqualTo("CAT-99");
        assertThat(created.getPriceVnd()).isEqualTo(35_000L);
        assertThat(created.isActive()).isTrue();
        assertThat(inventoryService.getAvailableCount(created)).isZero();

        // Cập nhật giá và tên
        mvc.perform(post("/products/" + created.getId() + "/edit").with(csrf()).session(manager)
                        .param("sku", "CAT-99")
                        .param("name", "Súp thưởng mèo Ciao 4 thanh")
                        .param("priceVnd", "42000")
                        .param("productCategory", "FOOD")
                        .param("petType", "CAT")
                        .param("weightGrams", "60")
                        .param("expiryDate", LocalDate.now().plusMonths(12).toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/products"));

        PetProduct updated = petCatalog.findById(created.getId()).orElseThrow();
        assertThat(updated.getName()).isEqualTo("Súp thưởng mèo Ciao 4 thanh");
        assertThat(updated.getPriceVnd()).isEqualTo(42_000L);

        // Ngừng kinh doanh (BR-08: không xóa cứng)
        mvc.perform(post("/products/" + created.getId() + "/deactivate").with(csrf()).session(manager))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/products"));

        PetProduct discontinued = petCatalog.findById(created.getId()).orElseThrow();
        assertThat(discontinued.isActive()).isFalse();
        assertThat(discontinued.getCategories().toList()).contains(PetProduct.CATEGORY_DISCONTINUED);
        assertThatThrownBy(() -> catalogService.validateProductForSale(discontinued))
                .isInstanceOf(CatalogValidationException.class)
                .hasMessageContaining("ngừng kinh doanh");

        // Mở bán lại (FR-04)
        mvc.perform(post("/products/" + created.getId() + "/reactivate").with(csrf()).session(manager))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/products"));

        PetProduct reactivated = petCatalog.findById(created.getId()).orElseThrow();
        assertThat(reactivated.isActive()).isTrue();
        assertThat(reactivated.getCategories().toList()).doesNotContain(PetProduct.CATEGORY_DISCONTINUED);
        assertThatCode(() -> catalogService.validateProductForSale(reactivated)).doesNotThrowAnyException();
    }

    @Test
    void filterProductsByPetTypeCategoryAndKeywordForEx04() throws Exception {
        MockHttpSession staff = login("staff", "STAFF");

        // Lọc Mèo + Thức ăn -> chỉ hiển thị thức ăn cho mèo
        mvc.perform(get("/products")
                        .param("petType", "CAT")
                        .param("category", "FOOD")
                        .session(staff))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("CAT-01")))
                .andExpect(content().string(containsString("CAT-EXP-01")))
                .andExpect(content().string(not(containsString("TOY-CAT-01"))))
                .andExpect(content().string(not(containsString("DOG-01"))));

        // Kết hợp lọc loại thú cưng + nhóm hàng + từ khóa
        mvc.perform(get("/products")
                        .param("petType", "CAT")
                        .param("category", "FOOD")
                        .param("keyword", "CAT-01")
                        .session(staff))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("CAT-01")))
                .andExpect(content().string(not(containsString("CAT-EXP-01"))));

        // Tổ hợp không có sản phẩm phù hợp
        mvc.perform(get("/products")
                        .param("petType", "FISH")
                        .param("category", "TOY")
                        .session(staff))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Không tìm thấy sản phẩm")));
    }

    @Test
    void invalidProductInputIsRejectedAndDoesNotCorruptCatalog() throws Exception {
        MockHttpSession manager = login("manager", "MANAGER");
        long initialCount = petCatalog.count();

        // Trùng mã SKU (BR-11)
        mvc.perform(post("/products").with(csrf()).session(manager)
                        .param("sku", "CAT-01")
                        .param("name", "Sản phẩm trùng mã")
                        .param("priceVnd", "50000")
                        .param("productCategory", "FOOD")
                        .param("petType", "CAT")
                        .param("expiryDate", LocalDate.now().plusMonths(6).toString()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("đã tồn tại")));

        // Giá bằng 0
        mvc.perform(post("/products").with(csrf()).session(manager)
                        .param("sku", "BAD-PRICE")
                        .param("name", "Sản phẩm giá 0")
                        .param("priceVnd", "0")
                        .param("productCategory", "TOY")
                        .param("petType", "DOG"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("lớn hơn 0")));

        // Trọng lượng âm
        mvc.perform(post("/products").with(csrf()).session(manager)
                        .param("sku", "BAD-WEIGHT")
                        .param("name", "Sản phẩm trọng lượng âm")
                        .param("priceVnd", "25000")
                        .param("productCategory", "TOY")
                        .param("petType", "DOG")
                        .param("weightGrams", "-10"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Khối lượng")));

        // Nhóm FOOD thiếu hạn sử dụng
        mvc.perform(post("/products").with(csrf()).session(manager)
                        .param("sku", "BAD-FOOD")
                        .param("name", "Hạt không có hạn")
                        .param("priceVnd", "60000")
                        .param("productCategory", "FOOD")
                        .param("petType", "CAT"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("hạn sử dụng")));

        assertThat(petCatalog.count()).isEqualTo(initialCount);
    }

    @Test
    void expiredFoodFailsSaleValidationAndSalespointCatalogSeesPetProducts() {
        PetProduct expired = petCatalog.findBySkuIgnoreCase("CAT-EXP-01").orElseThrow();
        assertThat(expired.isExpired(LocalDate.now())).isTrue();
        assertThat(expired.isSellable(LocalDate.now())).isFalse();
        assertThatThrownBy(() -> catalogService.validateProductForSale(expired))
                .isInstanceOf(CatalogValidationException.class)
                .hasMessageContaining("hết hạn");

        // Đảm bảo tích hợp tương thích với Catalog<Product> của Salespoint (TV2 đang dùng)
        assertThat(salespointCatalog.findAll().toList()).isNotEmpty();
    }

    @Test
    void staffCannotManageProducts() throws Exception {
        MockHttpSession staff = login("staff", "STAFF");
        PetProduct cat01 = petCatalog.findBySkuIgnoreCase("CAT-01").orElseThrow();

        mvc.perform(get("/products/new").session(staff)).andExpect(status().isForbidden());
        mvc.perform(post("/products").with(csrf()).session(staff)
                        .param("sku", "STAFF-TRY")
                        .param("name", "Không được phép")
                        .param("priceVnd", "10000")
                        .param("productCategory", "TOY")
                        .param("petType", "CAT"))
                .andExpect(status().isForbidden());
        mvc.perform(post("/products/" + cat01.getId() + "/deactivate").with(csrf()).session(staff))
                .andExpect(status().isForbidden());

        PetProduct discontinued = petCatalog.findBySkuIgnoreCase("ACC-BIRD-01").orElseThrow();
        mvc.perform(post("/products/" + discontinued.getId() + "/reactivate").with(csrf()).session(staff))
                .andExpect(status().isForbidden());
        assertThat(petCatalog.findById(discontinued.getId()).orElseThrow().isActive()).isFalse();
    }
}

package org.example.cart;

import org.example.catalog.PetProduct;
import org.example.catalog.PetProductCatalog;
import org.junit.jupiter.api.Test;
import org.salespointframework.order.Cart;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "demo.password=test-only-password")
@ActiveProfiles({"demo", "localdemo"})
@AutoConfigureMockMvc
@Transactional
class CartControllerTest {
    @Autowired MockMvc mvc;
    @Autowired PetProductCatalog catalog;

    private MockHttpSession login(String username) throws Exception {
        return (MockHttpSession) mvc.perform(post("/login").with(csrf())
                        .param("username", username)
                        .param("password", "test-only-password"))
                .andExpect(redirectedUrl("/"))
                .andReturn().getRequest().getSession(false);
    }

    private PetProduct findBySku(String sku) {
        return catalog.findBySkuIgnoreCase(sku).orElseThrow();
    }

    @Test
    void addTwoItemsCalculatesServerTotalAndRemovesSecondItem() throws Exception {
        var session = login("staff");
        var catFood = findBySku("CAT-01"); // 50.000
        var dogTreat = findBySku("DOG-02"); // 20.000

        mvc.perform(post("/cart/add").session(session).with(csrf())
                        .param("productId", catFood.getId().toString())
                        .param("quantity", "2"))
                .andExpect(redirectedUrl("/cart"))
                .andExpect(flash().attributeExists("successMessage"));

        mvc.perform(post("/cart/add").session(session).with(csrf())
                        .param("productId", dogTreat.getId().toString())
                        .param("quantity", "3"))
                .andExpect(redirectedUrl("/cart"));

        mvc.perform(get("/cart").session(session))
                .andExpect(status().isOk())
                .andExpect(model().attribute("totalQuantity", 5))
                .andExpect(model().attribute("totalVnd", 160_000L));

        Cart cart = (Cart) session.getAttribute("cart");
        assertThat(cart).isNotNull();
        String dogTreatItemId = cart.stream()
                .filter(item -> item.getProduct().getId().equals(dogTreat.getId()))
                .findFirst()
                .orElseThrow()
                .getId();

        mvc.perform(post("/cart/remove").session(session).with(csrf())
                        .param("itemId", dogTreatItemId))
                .andExpect(redirectedUrl("/cart"))
                .andExpect(flash().attributeExists("successMessage"));

        mvc.perform(get("/cart").session(session))
                .andExpect(status().isOk())
                .andExpect(model().attribute("totalQuantity", 2))
                .andExpect(model().attribute("totalVnd", 100_000L));
    }

    @Test
    void updateQuantitySetsExactAmountFromFourToThree() throws Exception {
        var session = login("staff");
        var catFood = findBySku("CAT-01"); // 50.000

        mvc.perform(post("/cart/add").session(session).with(csrf())
                        .param("productId", catFood.getId().toString())
                        .param("quantity", "4"))
                .andExpect(redirectedUrl("/cart"));

        mvc.perform(get("/cart").session(session))
                .andExpect(model().attribute("totalVnd", 200_000L));

        Cart cart = (Cart) session.getAttribute("cart");
        String itemId = cart.stream().findFirst().orElseThrow().getId();

        mvc.perform(post("/cart/update").session(session).with(csrf())
                        .param("itemId", itemId)
                        .param("quantity", "3"))
                .andExpect(redirectedUrl("/cart"))
                .andExpect(flash().attributeExists("successMessage"));

        mvc.perform(get("/cart").session(session))
                .andExpect(model().attribute("totalQuantity", 3))
                .andExpect(model().attribute("totalVnd", 150_000L));
    }

    @Test
    void rejectsZeroNegativeDecimalAndNonNumericQuantities() throws Exception {
        var session = login("staff");
        var catFood = findBySku("CAT-01");

        for (String invalidQty : new String[]{"0", "-2", "1.5", "abc", ""}) {
            mvc.perform(post("/cart/add").session(session).with(csrf())
                            .param("productId", catFood.getId().toString())
                            .param("quantity", invalidQty))
                    .andExpect(redirectedUrl("/cart"))
                    .andExpect(flash().attributeExists("errorMessage"));
        }

        mvc.perform(get("/cart").session(session))
                .andExpect(model().attribute("totalQuantity", 0))
                .andExpect(model().attribute("totalVnd", 0L));

        mvc.perform(post("/cart/add").session(session).with(csrf())
                        .param("productId", catFood.getId().toString())
                        .param("quantity", "2"))
                .andExpect(redirectedUrl("/cart"));

        Cart cart = (Cart) session.getAttribute("cart");
        String itemId = cart.stream().findFirst().orElseThrow().getId();

        for (String invalidQty : new String[]{"0", "-1", "2.5", "xyz"}) {
            mvc.perform(post("/cart/update").session(session).with(csrf())
                            .param("itemId", itemId)
                            .param("quantity", invalidQty))
                    .andExpect(redirectedUrl("/cart"))
                    .andExpect(flash().attributeExists("errorMessage"));
        }

        mvc.perform(get("/cart").session(session))
                .andExpect(model().attribute("totalQuantity", 2))
                .andExpect(model().attribute("totalVnd", 100_000L));
    }

    @Test
    void rejectsExpiredAndDiscontinuedPetProducts() throws Exception {
        var session = login("staff");
        var expired = findBySku("CAT-EXP-01");
        var discontinued = findBySku("ACC-BIRD-01");

        mvc.perform(post("/cart/add").session(session).with(csrf())
                        .param("productId", expired.getId().toString())
                        .param("quantity", "1"))
                .andExpect(redirectedUrl("/cart"))
                .andExpect(flash().attributeExists("errorMessage"));

        mvc.perform(post("/cart/add").session(session).with(csrf())
                        .param("productId", discontinued.getId().toString())
                        .param("quantity", "1"))
                .andExpect(redirectedUrl("/cart"))
                .andExpect(flash().attributeExists("errorMessage"));

        mvc.perform(get("/cart").session(session))
                .andExpect(model().attribute("totalQuantity", 0))
                .andExpect(model().attribute("totalVnd", 0L));
    }

    @Test
    void ignoresTamperedClientTotalParameter() throws Exception {
        var session = login("staff");
        var catFood = findBySku("CAT-01"); // 50.000

        mvc.perform(post("/cart/add").session(session).with(csrf())
                        .param("productId", catFood.getId().toString())
                        .param("quantity", "2")
                        .param("total", "1")
                        .param("price", "1"))
                .andExpect(redirectedUrl("/cart"));

        mvc.perform(get("/cart").session(session))
                .andExpect(model().attribute("totalVnd", 100_000L));
    }

    @Test
    void createCartMarksCreatedAndClearsPreviousItems() throws Exception {
        var session = login("staff");
        var catFood = findBySku("CAT-01");

        mvc.perform(get("/cart").session(session))
                .andExpect(status().isOk())
                .andExpect(model().attribute("cartCreated", false));

        mvc.perform(post("/cart/create").session(session).with(csrf()))
                .andExpect(redirectedUrl("/cart"))
                .andExpect(flash().attributeExists("successMessage"));

        mvc.perform(get("/cart").session(session))
                .andExpect(model().attribute("cartCreated", true))
                .andExpect(model().attribute("totalQuantity", 0));

        mvc.perform(post("/cart/add").session(session).with(csrf())
                        .param("productId", catFood.getId().toString())
                        .param("quantity", "2"))
                .andExpect(redirectedUrl("/cart"));

        mvc.perform(post("/cart/create").session(session).with(csrf()))
                .andExpect(redirectedUrl("/cart"))
                .andExpect(flash().attributeExists("successMessage"));

        mvc.perform(get("/cart").session(session))
                .andExpect(model().attribute("cartCreated", true))
                .andExpect(model().attribute("totalQuantity", 0))
                .andExpect(model().attribute("totalVnd", 0L));
    }

    @Test
    void increaseAndDecreaseQuantityAndBlockBelowOne() throws Exception {
        var session = login("staff");
        var catFood = findBySku("CAT-01"); // 50.000

        mvc.perform(post("/cart/add").session(session).with(csrf())
                        .param("productId", catFood.getId().toString())
                        .param("quantity", "2"))
                .andExpect(redirectedUrl("/cart"));

        Cart cart = (Cart) session.getAttribute("cart");
        String itemId = cart.stream().findFirst().orElseThrow().getId();

        mvc.perform(post("/cart/increase").session(session).with(csrf())
                        .param("itemId", itemId))
                .andExpect(redirectedUrl("/cart"))
                .andExpect(flash().attributeExists("successMessage"));

        mvc.perform(get("/cart").session(session))
                .andExpect(model().attribute("totalQuantity", 3))
                .andExpect(model().attribute("totalVnd", 150_000L));

        mvc.perform(post("/cart/decrease").session(session).with(csrf())
                        .param("itemId", itemId))
                .andExpect(redirectedUrl("/cart"))
                .andExpect(flash().attributeExists("successMessage"));

        mvc.perform(get("/cart").session(session))
                .andExpect(model().attribute("totalQuantity", 2))
                .andExpect(model().attribute("totalVnd", 100_000L));

        mvc.perform(post("/cart/decrease").session(session).with(csrf())
                        .param("itemId", itemId))
                .andExpect(redirectedUrl("/cart"));

        mvc.perform(post("/cart/decrease").session(session).with(csrf())
                        .param("itemId", itemId))
                .andExpect(redirectedUrl("/cart"))
                .andExpect(flash().attributeExists("errorMessage"));

        mvc.perform(get("/cart").session(session))
                .andExpect(model().attribute("totalQuantity", 1))
                .andExpect(model().attribute("totalVnd", 50_000L));
    }

    @Test
    void searchBySkuAndFilterByPetType() throws Exception {
        var session = login("staff");

        mvc.perform(get("/cart").session(session)
                        .param("keyword", "CAT-01"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("CAT-01")))
                .andExpect(content().string(not(containsString("DOG-02"))));

        mvc.perform(get("/cart").session(session)
                        .param("petType", "CAT"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("CAT-01")))
                .andExpect(content().string(containsString("TOY-CAT-01")))
                .andExpect(content().string(not(containsString("DOG-02"))));
    }

    @Test
    void managerIsForbiddenFromCartEndpoints() throws Exception {
        var session = login("manager");
        var catFood = findBySku("CAT-01");

        mvc.perform(get("/cart").session(session))
                .andExpect(status().isForbidden());

        mvc.perform(post("/cart/create").session(session).with(csrf()))
                .andExpect(status().isForbidden());

        mvc.perform(post("/cart/add").session(session).with(csrf())
                        .param("productId", catFood.getId().toString())
                        .param("quantity", "1"))
                .andExpect(status().isForbidden());

        mvc.perform(post("/cart/increase").session(session).with(csrf())
                        .param("itemId", "dummy"))
                .andExpect(status().isForbidden());

        mvc.perform(post("/cart/decrease").session(session).with(csrf())
                        .param("itemId", "dummy"))
                .andExpect(status().isForbidden());
    }
}

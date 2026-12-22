package org.example.cart;

import org.junit.jupiter.api.Test;
import org.salespointframework.catalog.Catalog;
import org.salespointframework.catalog.Product;
import org.salespointframework.order.Cart;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
    @Autowired Catalog<Product> catalog;

    private MockHttpSession login(String username) throws Exception {
        return (MockHttpSession) mvc.perform(post("/login").with(csrf())
                        .param("username", username)
                        .param("password", "test-only-password"))
                .andExpect(redirectedUrl("/"))
                .andReturn().getRequest().getSession(false);
    }

    private Product findProductByName(String name) {
        return catalog.findAll().stream()
                .filter(p -> name.equals(p.getName()))
                .findFirst()
                .orElseThrow();
    }

    @Test
    void addTwoItemsCalculatesServerTotalAndRemovesSecondItem() throws Exception {
        var session = login("staff");
        var catFood = findProductByName("Thức ăn mèo CAT-01"); // 50.000
        var dogTreat = findProductByName("Bánh thưởng chó DOG-02"); // 20.000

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
        var catFood = findProductByName("Thức ăn mèo CAT-01"); // 50.000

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
        var catFood = findProductByName("Thức ăn mèo CAT-01");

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
    void rejectsExpiredAndDiscontinuedProducts() throws Exception {
        var session = login("staff");
        var expired = findProductByName("Pate mèo hết hạn (mẫu)");
        var discontinued = findProductByName("Vòng cổ ngừng bán (mẫu)");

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
        var catFood = findProductByName("Thức ăn mèo CAT-01"); // 50.000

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
        var catFood = findProductByName("Thức ăn mèo CAT-01");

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
        var catFood = findProductByName("Thức ăn mèo CAT-01"); // 50.000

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
    void managerIsForbiddenFromCartEndpoints() throws Exception {
        var session = login("manager");
        var catFood = findProductByName("Thức ăn mèo CAT-01");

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

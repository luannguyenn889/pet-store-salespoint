package org.example.checkout;

import java.time.LocalDate;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import org.example.catalog.PetProduct;
import org.example.catalog.PetProductCatalog;
import org.example.catalog.PetType;
import org.example.catalog.ProductCategory;
import org.example.inventory.InventoryService;
import org.example.order.OrderService;
import org.example.order.PaymentType;
import org.javamoney.moneta.Money;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.order.Cart;
import org.salespointframework.order.Order;
import org.salespointframework.order.OrderCompletionFailure;
import org.salespointframework.order.OrderManagement;
import org.salespointframework.order.OrderStatus;
import org.salespointframework.quantity.Quantity;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.test.util.AopTestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.support.TransactionTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "demo.password=test-only-password",
        "spring.datasource.url=jdbc:h2:mem:petshop_checkout;DB_CLOSE_DELAY=-1"
})
@ActiveProfiles({"demo", "localdemo"})
@AutoConfigureMockMvc
class CheckoutControllerTest {
    @Autowired MockMvc mvc;
    @Autowired PetProductCatalog catalog;
    @Autowired UniqueInventory<UniqueInventoryItem> stock;
    @Autowired InventoryService inventoryService;
    @Autowired OrderManagement<Order> orders;
    @Autowired JdbcTemplate jdbc;
    @Autowired TransactionTemplate transactions;
    @Autowired @Qualifier("persistentUserAccountManagement") UserAccountManagement accounts;
    @SpyBean OrderService orderService;

    @ParameterizedTest
    @EnumSource(PaymentType.class)
    void completesOrderAndDeductsStockExactlyOnce(PaymentType type) throws Exception {
        PetProduct product = productWithStock(12);
        MockHttpSession session = add(product, 3, "staff");
        long before = orderCount();

        var receipt = receipt(checkout(session, "staff", type.name()));

        assertThat(receipt.totalVnd()).isEqualTo(150_000);
        assertThat(receipt.paymentLabel()).isEqualTo(type.getLabel());
        transactions.executeWithoutResult(status -> {
            var order = orders.get(Order.OrderIdentifier.of(receipt.orderId())).orElseThrow();
            assertThat(order.getOrderStatus()).isEqualTo(OrderStatus.COMPLETED);
            assertThat(order.getTotal()).isEqualTo(Money.of(150_000, "VND"));
            assertThat(PaymentType.fromPaymentMethod(order.getPaymentMethod())).isEqualTo(type);
        });
        assertThat(inventoryService.getAvailableCount(product)).isEqualTo(9);
        assertThat(orderCount()).isEqualTo(before + 1);
        assertThat(((Cart) session.getAttribute("cart")).isEmpty()).isTrue();

        mvc.perform(get("/cart").session(session).with(user("staff").roles("STAFF")))
                .andExpect(model().attribute("selectedPaymentType", PaymentType.CASH));
        assertThat(error(checkout(session, "staff", type.name()))).contains("Giỏ hàng đang trống");
        assertThat(inventoryService.getAvailableCount(product)).isEqualTo(9);
        assertThat(orderCount()).isEqualTo(before + 1);
    }

    @Test
    void rejectsTenWhenNineRemainAndKeepsCart() throws Exception {
        PetProduct product = productWithStock(9);
        MockHttpSession session = add(product, 10, "staff");
        long before = orderCount();

        assertThat(error(checkout(session, "staff", "BANK_TRANSFER"))).contains("hiện còn 9, yêu cầu 10");
        assertThat(inventoryService.getAvailableCount(product)).isEqualTo(9);
        assertThat(orderCount()).isEqualTo(before);
        Cart cart = (Cart) session.getAttribute("cart");
        assertThat(cart.getQuantity(product)).isEqualTo(Quantity.of(10));
        mvc.perform(get("/cart").session(session).with(user("staff").roles("STAFF")))
                .andExpect(model().attribute("selectedPaymentType", PaymentType.BANK_TRANSFER));

        String itemId = cart.stream().findFirst().orElseThrow().getId();
        mvc.perform(post("/cart/update").session(session).with(user("staff").roles("STAFF")).with(csrf())
                        .param("itemId", itemId).param("quantity", "3")
                        .param("paymentType", "BANK_TRANSFER"))
                .andExpect(redirectedUrl("/cart"));
        mvc.perform(get("/cart").session(session).with(user("staff").roles("STAFF")))
                .andExpect(model().attribute("selectedPaymentType", PaymentType.BANK_TRANSFER));
        assertThat(receipt(checkout(session, "staff", "BANK_TRANSFER")).paymentLabel())
                .isEqualTo(PaymentType.BANK_TRANSFER.getLabel());
        assertThat(inventoryService.getAvailableCount(product)).isEqualTo(6);
        assertThat(orderCount()).isEqualTo(before + 1);
    }

    @Test
    void cartEditsRememberSelectedPaymentAndNewCartResetsIt() throws Exception {
        PetProduct product = productWithStock(12);
        MockHttpSession session = add(product, 1, "staff");
        Cart cart = (Cart) session.getAttribute("cart");
        String itemId = cart.stream().findFirst().orElseThrow().getId();

        mvc.perform(post("/cart/increase").session(session).with(user("staff").roles("STAFF")).with(csrf())
                        .param("itemId", itemId).param("paymentType", "CARD"))
                .andExpect(redirectedUrl("/cart"));
        mvc.perform(post("/cart/update").session(session).with(user("staff").roles("STAFF")).with(csrf())
                        .param("itemId", itemId).param("quantity", "3"))
                .andExpect(redirectedUrl("/cart"));
        mvc.perform(get("/cart").session(session).with(user("staff").roles("STAFF")))
                .andExpect(model().attribute("selectedPaymentType", PaymentType.CARD));

        mvc.perform(post("/cart/clear").session(session).with(user("staff").roles("STAFF")).with(csrf()))
                .andExpect(redirectedUrl("/cart"));
        mvc.perform(get("/cart").session(session).with(user("staff").roles("STAFF")))
                .andExpect(model().attribute("selectedPaymentType", PaymentType.CARD));

        mvc.perform(post("/cart/create").session(session).with(user("staff").roles("STAFF")).with(csrf())
                        .param("paymentType", "CARD"))
                .andExpect(redirectedUrl("/cart"));
        mvc.perform(get("/cart").session(session).with(user("staff").roles("STAFF")))
                .andExpect(model().attribute("selectedPaymentType", PaymentType.CASH));
    }

    @Test
    void pricesFromCatalogAndIgnoresClientTotal() throws Exception {
        PetProduct product = productWithStock(12);
        MockHttpSession session = add(product, 3, "staff");
        PetProduct persisted = catalog.findById(product.getId()).orElseThrow();
        persisted.setPrice(Money.of(55_000, "VND"));
        catalog.save(persisted);

        var receipt = receipt(checkout(session, "staff", "CARD"));

        assertThat(receipt.totalVnd()).isEqualTo(165_000);
        transactions.executeWithoutResult(status ->
                assertThat(orders.get(Order.OrderIdentifier.of(receipt.orderId())).orElseThrow().getTotal())
                        .isEqualTo(Money.of(165_000, "VND")));
    }

    @Test
    void rejectsProductDiscontinuedAfterItWasAdded() throws Exception {
        PetProduct product = productWithStock(12);
        MockHttpSession session = add(product, 3, "staff");
        long before = orderCount();
        PetProduct persisted = catalog.findById(product.getId()).orElseThrow();
        persisted.discontinue();
        catalog.save(persisted);

        assertThat(error(checkout(session, "staff", "CASH"))).contains("đã ngừng kinh doanh");
        assertThat(inventoryService.getAvailableCount(product)).isEqualTo(12);
        assertThat(orderCount()).isEqualTo(before);
        assertThat(((Cart) session.getAttribute("cart")).isEmpty()).isFalse();
    }

    @Test
    void rollsBackStockAndOrderWhenFailureOccursAfterCompletion() throws Exception {
        PetProduct product = productWithStock(12);
        MockHttpSession session = add(product, 3, "staff");
        long before = orderCount();
        OrderService target = AopTestUtils.getUltimateTargetObject(orderService);
        doAnswer(invocation -> {
            invocation.callRealMethod();
            assertThat(inventoryService.getAvailableCount(product)).isEqualTo(9);
            assertThat(orderCount()).isEqualTo(before + 1);
            System.out.println("CHECKOUT_ROLLBACK: trước rollback, tồn 9 và đã ghi 1 đơn trong transaction.");
            throw new IllegalStateException("Lỗi mô phỏng sau completeOrder");
        }).when(target).createAndCompleteOrder(any(Cart.class), eq(PaymentType.CASH));

        assertThat(error(checkout(session, "staff", "CASH"))).contains("Giỏ hàng vẫn được giữ");
        assertThat(inventoryService.getAvailableCount(product)).isEqualTo(12);
        assertThat(orderCount()).isEqualTo(before);
        assertThat(((Cart) session.getAttribute("cart")).getQuantity(product)).isEqualTo(Quantity.of(3));
        System.out.println("CHECKOUT_ROLLBACK: sau rollback, tồn 12, không có đơn mới, giỏ còn 3.");
    }

    @Test
    void onlyOneCashierCanSellLastUnit() throws Exception {
        PetProduct product = productWithStock(1);
        MockHttpSession first = add(product, 1, "staff");
        MockHttpSession second = add(product, 1, "staff2");
        long before = orderCount();
        var start = new CountDownLatch(1);

        try (var workers = Executors.newFixedThreadPool(2)) {
            var saleA = workers.submit(() -> { start.await(); return checkout(first, "staff", "CASH"); });
            var saleB = workers.submit(() -> { start.await(); return checkout(second, "staff2", "CASH"); });
            start.countDown();

            var flashes = java.util.List.of(saleA.get(15, TimeUnit.SECONDS).getFlashMap(),
                    saleB.get(15, TimeUnit.SECONDS).getFlashMap());
            assertThat(flashes).filteredOn(flash -> flash.containsKey("receipt")).hasSize(1);
            assertThat(flashes).filteredOn(flash -> flash.containsKey("errorMessage")).singleElement()
                    .satisfies(flash -> assertThat(flash.get("errorMessage").toString()).contains("hiện còn 0"));
        }
        assertThat(inventoryService.getAvailableCount(product)).isZero();
        assertThat(orderCount()).isEqualTo(before + 1);
    }

    @Test
    void rejectsMissingOrUnknownPaymentAndManagerRole() throws Exception {
        PetProduct product = productWithStock(12);
        MockHttpSession session = add(product, 1, "staff");
        long before = orderCount();

        assertThat(error(checkout(session, "staff", ""))).contains("Vui lòng chọn");
        assertThat(error(checkout(session, "staff", "UNKNOWN"))).contains("không hợp lệ");
        mvc.perform(post("/checkout").session(session).with(user("manager").roles("MANAGER")).with(csrf())
                .param("paymentType", "CASH")).andExpect(status().isForbidden());
        assertThat(orderCount()).isEqualTo(before);
        assertThat(inventoryService.getAvailableCount(product)).isEqualTo(12);
    }

    @Test
    void salespointRejectsCompletingAnUnpaidOrder() {
        PetProduct product = productWithStock(12);
        var seller = accounts.findByUsername("staff").orElseThrow();
        Order unpaid = new Order(seller.getId(), PaymentType.CASH.toPaymentMethod());
        unpaid.addOrderLine(product, Quantity.of(3));

        assertThatThrownBy(() -> orders.completeOrder(unpaid)).isInstanceOf(OrderCompletionFailure.class);
        assertThat(inventoryService.getAvailableCount(product)).isEqualTo(12);
    }

    private PetProduct productWithStock(int quantity) {
        String sku = "CHECK-" + UUID.randomUUID().toString().substring(0, 8);
        var product = catalog.save(new PetProduct(sku, "Thức ăn kiểm thử checkout", Money.of(50_000, "VND"),
                ProductCategory.FOOD, PetType.CAT, 100, LocalDate.now().plusDays(30), null));
        stock.save(new UniqueInventoryItem(product, Quantity.of(quantity)));
        return product;
    }

    private MockHttpSession add(PetProduct product, int quantity, String username) throws Exception {
        MockHttpSession session = new MockHttpSession();
        mvc.perform(post("/cart/add").session(session).with(user(username).roles("STAFF")).with(csrf())
                .param("productId", product.getId().toString()).param("quantity", Integer.toString(quantity)))
                .andExpect(redirectedUrl("/cart"));
        return session;
    }

    private MvcResult checkout(MockHttpSession session, String username, String type) throws Exception {
        return mvc.perform(post("/checkout").session(session).with(user(username).roles("STAFF")).with(csrf())
                .param("paymentType", type).param("totalPrice", "1"))
                .andExpect(redirectedUrl("/cart"))
                .andReturn();
    }

    private long orderCount() {
        return jdbc.queryForObject("SELECT COUNT(*) FROM orders", Long.class);
    }

    private static CheckoutService.Receipt receipt(MvcResult result) {
        assertThat(result.getFlashMap().containsKey("receipt")).isTrue();
        return (CheckoutService.Receipt) result.getFlashMap().get("receipt");
    }

    private static String error(MvcResult result) {
        assertThat(result.getFlashMap().containsKey("errorMessage")).isTrue();
        return (String) result.getFlashMap().get("errorMessage");
    }
}

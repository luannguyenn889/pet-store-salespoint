package org.example.order;

import java.util.Map;

import org.javamoney.moneta.Money;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.example.catalog.PetProduct;
import org.example.catalog.PetType;
import org.example.catalog.ProductCategory;
import org.salespointframework.catalog.Catalog;
import org.salespointframework.catalog.Product;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.order.Cart;
import org.salespointframework.order.Order;
import org.salespointframework.order.OrderManagement;
import org.salespointframework.order.OrderStatus;
import org.salespointframework.quantity.Quantity;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "demo.password=test-only-password")
@ActiveProfiles({"demo", "localdemo"})
@AutoConfigureMockMvc
@Transactional
class OrderFlowAndHistoryTest {

    @Autowired MockMvc mvc;
    @Autowired OrderService orderService;
    @Autowired OrderManagement<Order> orderManagement;
    @Autowired Catalog<Product> catalog;
    @Autowired UniqueInventory<UniqueInventoryItem> inventory;
    @Autowired
    @Qualifier("persistentUserAccountManagement")
    UserAccountManagement accounts;

    private Product catFood;
    private Product dogToy;

    @BeforeEach
    void setUp() {
        catFood = catalog.save(new PetProduct("ORDER-FOOD", "Pate Mèo Cá Ngừ", Money.of(50_000, "VND"),
                ProductCategory.FOOD, PetType.CAT, 100, java.time.LocalDate.now().plusYears(1), null));
        dogToy = catalog.save(new PetProduct("ORDER-TOY", "Bóng Cao Su Gai", Money.of(30_000, "VND"),
                ProductCategory.TOY, PetType.DOG, null, null, null));
        inventory.save(new UniqueInventoryItem(catFood, Quantity.of(20)));
        inventory.save(new UniqueInventoryItem(dogToy, Quantity.of(20)));
    }

    /**
     * TV3-12 – Giữ giá và phương thức thanh toán (FR-10, FR-12).
     * Sau khi tăng giá lên 99.000 đồng, đơn chuyển khoản đã hoàn tất vẫn phải ghi ba gói giá 50.000 đồng,
     * tổng 150.000 đồng.
     * D04: H2 LT-41 · MySQL LT-56.
     */
    @Test
    @WithMockUser(username = "staff", roles = "STAFF")
    void staffSavesCompletedOrderWithSnapshotUnitPrice() throws Exception {
        Cart cart = new Cart();
        cart.addOrUpdateItem(catFood, Quantity.of(3));

        Order.OrderIdentifier orderId = orderService.createAndCompleteOrder(cart, PaymentType.BANK_TRANSFER);
        Order saved = orderManagement.get(orderId).orElseThrow();

        assertThat(saved.getOrderStatus()).isEqualTo(OrderStatus.COMPLETED);
        assertThat(saved.getTotal()).isEqualTo(Money.of(150_000, "VND"));
        assertThat(PaymentType.fromPaymentMethod(saved.getPaymentMethod())).isEqualTo(PaymentType.BANK_TRANSFER);

        // Thay đổi giá sản phẩm sau khi bán; BR-08 yêu cầu đơn cũ vẫn giữ nguyên giá lúc bán.
        catFood.setPrice(Money.of(99_000, "VND"));
        catalog.save(catFood);

        var detail = orderService.getVisibleOrder(orderId.toString());
        assertThat(detail.sellerUsername()).isEqualTo("staff");
        assertThat(detail.totalQuantity()).isEqualTo(3);
        assertThat(detail.totalFormatted()).isEqualTo("150.000 ₫");
        assertThat(detail.lines()).hasSize(1);
        assertThat(detail.lines().get(0).unitPriceFormatted()).isEqualTo("50.000 ₫");
        assertThat(detail.lines().get(0).lineTotalFormatted()).isEqualTo("150.000 ₫");

        mvc.perform(get("/orders/" + orderId).with(user("staff").roles("STAFF")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Pate Mèo Cá Ngừ")))
                .andExpect(content().string(containsString("50.000 ₫")))
                .andExpect(content().string(containsString("150.000 ₫")));
    }

    /**
     * TV3-10 – Mở lại hóa đơn (FR-12, EX-07).
     * Mở hóa đơn hai lần phải hiển thị nút in và tổng 60.000 đồng mà không làm thay đổi tồn kho sau bán.
     * D04: H2 LT-39 · MySQL LT-54.
     */
    @Test
    @WithMockUser(username = "staff", roles = "STAFF")
    void reopeningInvoicePreservesStockAndOriginalTotal() throws Exception {
        Cart cart = new Cart();
        cart.addOrUpdateItem(dogToy, Quantity.of(2));
        var id = orderService.createAndCompleteOrder(cart, PaymentType.CASH);
        var remaining = inventory.findByProduct(dogToy).orElseThrow().getQuantity();

        for (int i = 0; i < 2; i++) {
            mvc.perform(get("/orders/" + id))
                    .andExpect(status().isOk())
                    .andExpect(content().string(containsString("Hóa đơn bán hàng")))
                    .andExpect(content().string(containsString("window.print()")))
                    .andExpect(content().string(containsString("60.000 ₫")));
        }
        assertThat(inventory.findByProduct(dogToy).orElseThrow().getQuantity()).isEqualTo(remaining);
        assertThat(orderManagement.get(id).orElseThrow().getTotal()).isEqualTo(Money.of(60_000, "VND"));
    }

    /**
     * TV3-13 – Quản lý không được lập đơn (FR-02, FR-10).
     * Người quản lý gọi trực tiếp dịch vụ tạo đơn phải nhận {@code AccessDeniedException}.
     * D04: H2 LT-42 · MySQL LT-57.
     */
    @Test
    @WithMockUser(username = "manager", roles = "MANAGER")
    void managerCannotCreateOrder() {
        assertThatThrownBy(() -> orderService.createAndCompleteOrder(
                Map.of(catFood, Quantity.of(1)), PaymentType.CASH))
                .isInstanceOf(AccessDeniedException.class);
    }

    /**
     * TV3-15 – Từ chối giỏ trống (FR-10).
     * Dịch vụ phải từ chối giỏ trống bằng {@code IllegalArgumentException} dù nhân viên đã chọn tiền mặt.
     * D04: H2 LT-44 · MySQL LT-59.
     */
    @Test
    @WithMockUser(username = "staff", roles = "STAFF")
    void emptyCartIsRejected() {
        assertThatThrownBy(() -> orderService.createAndCompleteOrder(new Cart(), PaymentType.CASH))
                .isInstanceOf(IllegalArgumentException.class);
    }

    /**
     * TV3-14 – Giới hạn xem và in đơn (FR-12, EX-07).
     * Quản lý xem được cả hai đơn. Nhân viên chỉ thấy đơn của mình và nhận 403, không có nút in khi mở đơn
     * của người khác.
     * D04: H2 LT-43 · MySQL LT-58.
     */
    @Test
    void managerSeesAllOrdersWhileStaffSeesOnlyOwnOrders() throws Exception {
        var staffAccount = accounts.findByUsername("staff").orElseThrow();
        var staff2Account = accounts.findByUsername("staff2").orElseThrow();

        Order staffOrder = new Order(staffAccount.getId(), PaymentType.CASH.toPaymentMethod());
        staffOrder.addOrderLine(catFood, Quantity.of(1));
        staffOrder.addChargeLine(Money.of(0, "VND"), "Không phụ phí");
        orderManagement.save(staffOrder);
        orderManagement.payOrder(staffOrder);
        orderManagement.completeOrder(staffOrder);

        Order staff2Order = new Order(staff2Account.getId(), PaymentType.CARD.toPaymentMethod());
        staff2Order.addOrderLine(dogToy, Quantity.of(2));
        staff2Order.addChargeLine(Money.of(0, "VND"), "Không phụ phí");
        orderManagement.save(staff2Order);
        orderManagement.payOrder(staff2Order);
        orderManagement.completeOrder(staff2Order);

        String staffOrderId = staffOrder.getId().toString();
        String staff2OrderId = staff2Order.getId().toString();

        // Quản lý xem được cả hai đơn và mở được chi tiết từng đơn.
        mvc.perform(get("/orders").with(user("manager").roles("MANAGER")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(staffOrderId)))
                .andExpect(content().string(containsString(staff2OrderId)));

        mvc.perform(get("/orders/" + staff2OrderId).with(user("manager").roles("MANAGER")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("window.print()")))
                .andExpect(content().string(containsString("Bóng Cao Su Gai")));

        // Nhân viên chỉ thấy đơn của mình và bị trả về HTTP 403 khi mở trực tiếp đơn của nhân viên khác.
        mvc.perform(get("/orders").with(user("staff").roles("STAFF")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(staffOrderId)))
                .andExpect(content().string(not(containsString(staff2OrderId))));

        mvc.perform(get("/orders/" + staff2OrderId).with(user("staff").roles("STAFF")))
                .andExpect(status().isForbidden())
                .andExpect(content().string(not(containsString("window.print()"))));
    }

    /**
     * TV3-11 – Đơn không tồn tại hoặc chưa hoàn tất (FR-12).
     * Mã đơn không tồn tại và đơn còn ở trạng thái OPEN đều phải trả về 404 khi xem chi tiết.
     * D04: H2 LT-40 · MySQL LT-55.
     */
    @Test
    void unknownAndOpenOrdersReturn404() throws Exception {
        mvc.perform(get("/orders/does-not-exist").with(user("manager").roles("MANAGER")))
                .andExpect(status().isNotFound());

        var staffAccount = accounts.findByUsername("staff").orElseThrow();
        Order openOrder = new Order(staffAccount.getId(), PaymentType.CASH.toPaymentMethod());
        openOrder.addOrderLine(catFood, Quantity.of(1));
        orderManagement.save(openOrder);

        mvc.perform(get("/orders/" + openOrder.getId()).with(user("staff").roles("STAFF")))
                .andExpect(status().isNotFound());
    }
}

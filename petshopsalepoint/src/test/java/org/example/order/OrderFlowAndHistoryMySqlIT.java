package org.example.order;

import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

import org.javamoney.moneta.Money;
import org.junit.jupiter.api.Test;
import org.example.catalog.PetProduct;
import org.example.catalog.PetType;
import org.example.catalog.ProductCategory;
import org.salespointframework.catalog.Catalog;
import org.salespointframework.catalog.Product;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.order.OrderCompletionFailure;
import org.salespointframework.quantity.Quantity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.util.TestPropertyValues;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.support.GenericApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

// Chạy riêng kiểm thử tích hợp MySQL: mvn test -Dtest=OrderFlowAndHistoryMySqlIT
@ActiveProfiles(profiles = "demo", inheritProfiles = false)
@ContextConfiguration(initializers = OrderFlowAndHistoryMySqlIT.IsolatedDatabase.class)
@DirtiesContext
class OrderFlowAndHistoryMySqlIT extends OrderFlowAndHistoryTest {
    private static final String SCHEMA = "petshop_order_it_" + UUID.randomUUID().toString().replace("-", "");

    static class IsolatedDatabase implements ApplicationContextInitializer<ConfigurableApplicationContext> {
        @Override
        public void initialize(ConfigurableApplicationContext context) {
            var env = context.getEnvironment();
            var match = Pattern.compile("^(jdbc:mysql://(?:localhost|127[.]0[.]0[.]1)(?::[0-9]+)?/)[^?]*(.*)$")
                    .matcher(env.getRequiredProperty("spring.datasource.url"));
            if (!match.matches()) {
                throw new IllegalStateException("Chỉ hỗ trợ MySQL cục bộ (localhost/127.0.0.1).");
            }
            String server = match.group(1) + match.group(2);
            String user = env.getRequiredProperty("spring.datasource.username");
            String password = env.getRequiredProperty("spring.datasource.password");
            execute(server, user, password, "CREATE DATABASE " + SCHEMA + " CHARACTER SET utf8mb4");
            ((GenericApplicationContext) context).getDefaultListableBeanFactory()
                    .registerDisposableBean("removeOrderTestSchema", () -> {
                        execute(server, user, password, "DROP DATABASE " + SCHEMA);
                        System.out.println("ORDER_MYSQL: đã xóa schema tạm " + SCHEMA);
                    });
            TestPropertyValues.of(
                    "spring.datasource.url=" + match.group(1) + SCHEMA + match.group(2),
                    "spring.jpa.hibernate.ddl-auto=update",
                    "spring.jpa.show-sql=false",
                    "spring.sql.init.mode=never"
            ).applyTo(context);
        }

        private static void execute(String url, String user, String password, String sql) {
            try (var connection = DriverManager.getConnection(url, user, password);
                 var statement = connection.createStatement()) {
                statement.executeUpdate(sql);
            } catch (SQLException ex) {
                throw new IllegalStateException("Thao tác schema MySQL thất bại, SQL state " + ex.getSQLState(), ex);
            }
        }
    }

    /**
     * TV3-16 – Đối chiếu giá lịch sử bằng SQL (FR-10, FR-12).
     * Bán hai gói giá 80.000 đồng rồi đổi giá lên 120.000 đồng. MySQL phải giữ đơn COMPLETED, thành tiền
     * dòng 160.000 đồng và tồn còn 8.
     * D04: MySQL LT-60.
     */
    @Test
    @WithMockUser(username = "staff", roles = "STAFF")
    void verifyMySqlOrderPersistenceAndSnapshot(@Autowired JdbcTemplate jdbc,
                                                @Autowired Catalog<Product> productCatalog,
                                                @Autowired UniqueInventory<UniqueInventoryItem> stock) throws SQLException {
        try (var connection = jdbc.getDataSource().getConnection()) {
            assertThat(connection.getMetaData().getDatabaseProductName()).isEqualTo("MySQL");
            assertThat(connection.getCatalog()).isEqualTo(SCHEMA);
            System.out.println("ORDER_MYSQL: MySQL " + connection.getMetaData().getDatabaseProductVersion());
        }

        Product food = productCatalog.save(new PetProduct("ORDER-MYSQL-FOOD", "Hạt Mèo Test MySQL", Money.of(80_000, "VND"),
                ProductCategory.FOOD, PetType.CAT, 100, java.time.LocalDate.now().plusYears(1), null));
        stock.save(new UniqueInventoryItem(food, Quantity.of(10)));

        var orderId = orderService.createAndCompleteOrder(Map.of(food, Quantity.of(2)), PaymentType.BANK_TRANSFER);
        jdbc.execute("SELECT 1");

        // Đổi giá sản phẩm sau khi bán để đối chiếu snapshot trong bảng order_line trên MySQL.
        food.setPrice(Money.of(120_000, "VND"));
        productCatalog.save(food);

        var orderRows = jdbc.queryForList("""
                SELECT order_id, order_status, payment_method
                FROM orders
                WHERE order_id = ?
                """, orderId.toString());
        assertThat(orderRows).hasSize(1);
        assertThat(orderRows.get(0).get("order_status")).isEqualTo("COMPLETED");

        var lineRows = jdbc.queryForList("""
                SELECT product_name, price
                FROM order_line
                WHERE product_name = ?
                """, "Hạt Mèo Test MySQL");
        assertThat(lineRows).hasSize(1);
        assertThat(lineRows.get(0).get("product_name")).isEqualTo("Hạt Mèo Test MySQL");
        assertThat(String.valueOf(lineRows.get(0).get("price"))).contains("160000");

        var lineColumns = jdbc.queryForList("SHOW COLUMNS FROM order_line");
        System.out.println("ORDER_MYSQL: cột thực tế bảng order_line = "
                + lineColumns.stream().map(c -> String.valueOf(c.get("Field"))).toList());

        // Tồn kho sau khi hoàn tất đơn phải giảm từ 10 xuống 8.
        var remaining = stock.findByProduct(food).orElseThrow().getQuantity();
        assertThat(remaining).isEqualTo(Quantity.of(8));
        System.out.println("ORDER_MYSQL: đã xác minh orders, order_line snapshot và trừ kho trên MySQL");
    }

    /**
     * TV3-17 – Không trừ tồn khi đơn thất bại (FR-10, FR-11).
     * Khi mua 5 sản phẩm nhưng chỉ còn 2, dịch vụ phải báo {@code OrderCompletionFailure} và giữ nguyên
     * tồn kho là 2.
     * D04: MySQL LT-61.
     */
    @Test
    @WithMockUser(username = "staff", roles = "STAFF")
    void failedOrderDoesNotReduceInventory(@Autowired Catalog<Product> productCatalog,
                                           @Autowired UniqueInventory<UniqueInventoryItem> stock) {
        Product toy = productCatalog.save(new PetProduct("ORDER-MYSQL-TOY", "Bóng Chó Ít Hàng", Money.of(40_000, "VND"),
                ProductCategory.TOY, PetType.DOG, null, null, null));
        stock.save(new UniqueInventoryItem(toy, Quantity.of(2)));

        assertThatThrownBy(() -> orderService.createAndCompleteOrder(Map.of(toy, Quantity.of(5)), PaymentType.CASH))
                .isInstanceOf(OrderCompletionFailure.class);

        var remaining = stock.findByProduct(toy).orElseThrow().getQuantity();
        assertThat(remaining).isEqualTo(Quantity.of(2));
        System.out.println("ORDER_MYSQL: giao dịch vượt tồn kho bị từ chối và giữ nguyên tồn kho = 2");
    }
}

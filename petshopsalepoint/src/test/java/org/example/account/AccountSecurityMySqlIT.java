package org.example.account;

import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.UUID;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.util.TestPropertyValues;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.support.GenericApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;

import static org.assertj.core.api.Assertions.assertThat;

// Explicit opt-in: mvn -Dtest=AccountSecurityMySqlIT test
@ActiveProfiles(profiles = "demo", inheritProfiles = false)
@ContextConfiguration(initializers = AccountSecurityMySqlIT.IsolatedDatabase.class)
@DirtiesContext
class AccountSecurityMySqlIT extends AccountSecurityTest {
    private static final String SCHEMA = "petshop_auth_it_" + UUID.randomUUID().toString().replace("-", "");

    static class IsolatedDatabase implements ApplicationContextInitializer<ConfigurableApplicationContext> {
        @Override
        public void initialize(ConfigurableApplicationContext context) {
            var env = context.getEnvironment();
            var match = Pattern.compile("^(jdbc:mysql://(?:localhost|127[.]0[.]0[.]1)(?::[0-9]+)?/)[^?]*(.*)$")
                    .matcher(env.getRequiredProperty("spring.datasource.url"));
            if (!match.matches()) {
                throw new IllegalStateException("Only local MySQL is supported");
            }
            String server = match.group(1) + match.group(2);
            String user = env.getRequiredProperty("spring.datasource.username");
            String password = env.getRequiredProperty("spring.datasource.password");
            execute(server, user, password, "CREATE DATABASE " + SCHEMA + " CHARACTER SET utf8mb4");
            ((GenericApplicationContext) context).getDefaultListableBeanFactory()
                    .registerDisposableBean("removeAuthTestSchema", () -> {
                        execute(server, user, password, "DROP DATABASE " + SCHEMA);
                        System.out.println("AUTH_MYSQL: temporary schema removed");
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
                throw new IllegalStateException("MySQL test schema operation failed, SQL state " + ex.getSQLState(), ex);
            }
        }
    }

    /**
     * TV3-09 – Tài khoản và mật khẩu trên MySQL (FR-01, FR-02).
     * Truy vấn MySQL phải trả về đúng ba tài khoản mẫu đang hoạt động, đúng vai trò và mật khẩu băm BCrypt
     * khớp dữ liệu thử.
     * D04: MySQL LT-53.
     */
    @Test
    void verifyMySqlAccountsAndPasswordEncoding(@Autowired JdbcTemplate jdbc, @Autowired PasswordEncoder encoder)
            throws SQLException {
        try (var connection = jdbc.getDataSource().getConnection()) {
            assertThat(connection.getMetaData().getDatabaseProductName()).isEqualTo("MySQL");
            assertThat(connection.getCatalog()).isEqualTo(SCHEMA);
            System.out.println("AUTH_MYSQL: MySQL " + connection.getMetaData().getDatabaseProductVersion());
        }
        var users = jdbc.query("""
                SELECT u.username, r.name, u.`value` AS encoded
                FROM user_account u JOIN user_account_roles r
                ON u.user_account_id = r.user_account_user_account_id
                WHERE u.enabled = 1
                """, (row, index) -> {
            var hash = row.getString("encoded");
            assertThat(hash.matches("(?:[{]bcrypt[}])?[$]2[aby][$][0-9]{2}[$].{53}")).isTrue();
            assertThat(encoder.matches("test-only-password", hash)).isTrue();
            return row.getString("username") + ":" + row.getString("name");
        });
        assertThat(users).containsExactlyInAnyOrder("manager:MANAGER", "staff:STAFF", "staff2:STAFF");
        System.out.println("AUTH_MYSQL: 3 enabled accounts, roles and BCrypt verified");
    }
}

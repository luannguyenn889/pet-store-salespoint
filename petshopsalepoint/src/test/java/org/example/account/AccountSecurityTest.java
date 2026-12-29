package org.example.account;

import org.junit.jupiter.api.Test;
import org.salespointframework.core.DataInitializer;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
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
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "demo.password=test-only-password")
@ActiveProfiles({"demo", "localdemo"})
@AutoConfigureMockMvc
class AccountSecurityTest {
    @Autowired MockMvc mvc;
    @Autowired
    @Qualifier("persistentUserAccountManagement")
    UserAccountManagement accounts;

    @Autowired DataInitializer demoAccounts;

    private MockHttpSession login(String name, String role) throws Exception {
        return (MockHttpSession) mvc.perform(post("/login").with(csrf())
                        .param("username", name).param("password", "test-only-password"))
                .andExpect(authenticated().withUsername(name).withRoles(role))
                .andExpect(redirectedUrl("/")).andReturn().getRequest().getSession(false);
    }

    /**
     * TV3-06 – Khách truy cập trang nội bộ (FR-01).
     * Khách được mở trang đăng nhập có mã CSRF. Các trang nội bộ phải chuyển khách về trang đăng nhập.
     * D04: H2 LT-06 · MySQL LT-50.
     */
    @Test
    void guestMustLogin() throws Exception {
        mvc.perform(get("/login")).andExpect(status().isOk()).andExpect(content().string(containsString("_csrf")));
        for (String url : new String[]{"/", "/inventory", "/orders", "/cart"}) {
            mvc.perform(get(url)).andExpect(redirectedUrlPattern("**/login"));
        }
    }

    /**
     * TV3-03 – Thiếu thông tin đăng nhập (FR-01).
     * Biểu mẫu phải báo đúng trường bị thiếu khi bỏ trống cả hai trường, tên đăng nhập hoặc mật khẩu.
     * D04: H2 LT-03 · MySQL LT-47.
     */
    @Test
    void missingLoginFieldsAreRejectedBeforeAuthentication() throws Exception {
        mvc.perform(post("/login").with(csrf()))
                .andExpect(unauthenticated()).andExpect(redirectedUrl("/login?missing=both"));
        mvc.perform(post("/login").with(csrf()).param("username", "   ").param("password", "secret"))
                .andExpect(unauthenticated()).andExpect(redirectedUrl("/login?missing=username"));
        mvc.perform(post("/login").with(csrf()).param("username", "manager").param("password", ""))
                .andExpect(unauthenticated()).andExpect(redirectedUrl("/login?missing=password"));
        mvc.perform(get("/login?missing=both"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Vui lòng nhập tên đăng nhập.")))
                .andExpect(content().string(containsString("Vui lòng nhập mật khẩu.")))
                .andExpect(content().string(not(containsString("hidden=\"hidden\""))));
    }

    /**
     * TV3-02 – Đăng nhập sai mật khẩu (FR-01).
     * Khi manager nhập sai mật khẩu, hệ thống phải từ chối xác thực và hiển thị lỗi đăng nhập.
     * D04: H2 LT-02 · MySQL LT-46.
     */
    @Test
    void badPasswordDoesNotStartAuthenticatedSession() throws Exception {
        mvc.perform(post("/login").with(csrf()).param("username", "manager").param("password", "wrong"))
                .andExpect(unauthenticated()).andExpect(redirectedUrl("/login?error"));
        mvc.perform(get("/login?error")).andExpect(content().string(containsString("Không thể đăng nhập")));
    }

    /**
     * TV3-04 – Từ chối tài khoản bị khóa (FR-01).
     * Tài khoản staff2 đã bị vô hiệu hóa phải bị từ chối ngay cả khi nhập đúng mật khẩu.
     * D04: H2 LT-04 · MySQL LT-48.
     */
    @Test
    @Transactional
    void disabledAccountCannotLogin() throws Exception {
        var staff = accounts.findByUsername("staff2").orElseThrow();
        accounts.disable(staff.getId());
        mvc.perform(post("/login").with(csrf()).param("username", "staff2")
                        .param("password", "test-only-password"))
                .andExpect(unauthenticated()).andExpect(redirectedUrl("/login?error"));
    }

    /**
     * TV3-05 – Quyền của quản lý (FR-02).
     * Quản lý được nhập hàng, thêm sản phẩm và xem đơn. Truy cập giỏ hoặc thanh toán phải trả về 403.
     * D04: H2 LT-05 · MySQL LT-49.
     */
    @Test
    void managerCanRestockButCannotSell() throws Exception {
        var session = login("manager", "MANAGER");
        mvc.perform(get("/").session(session)).andExpect(model().attribute("username", "manager"))
                .andExpect(content().string(containsString("/inventory/restock")))
                .andExpect(content().string(not(containsString("/cart"))));
        for (String url : new String[]{"/inventory/restock", "/products/new", "/orders"}) {
            mvc.perform(get(url).session(session)).andExpect(status().isOk());
        }
        mvc.perform(get("/cart").session(session)).andExpect(status().isForbidden());
        mvc.perform(post("/checkout").session(session).with(csrf())).andExpect(status().isForbidden());
    }

    /**
     * TV3-07 – Quyền của nhân viên (FR-02).
     * Nhân viên được xem hàng, kho, giỏ và đơn. Yêu cầu quản lý sản phẩm hoặc nhập kho phải trả về 403 dù
     * có mã CSRF hợp lệ.
     * D04: H2 LT-07 · MySQL LT-51.
     */
    @Test
    void staffCanSellButCannotManageEvenWithValidCsrf() throws Exception {
        var session = login("staff", "STAFF");
        mvc.perform(get("/").session(session)).andExpect(model().attribute("username", "staff"))
                .andExpect(content().string(containsString("/cart")))
                .andExpect(content().string(not(containsString("/inventory/restock"))));
        for (String url : new String[]{"/products", "/inventory", "/cart", "/orders"}) {
            mvc.perform(get(url).session(session)).andExpect(status().isOk());
        }
        for (String url : new String[]{"/products/new", "/inventory/restock", "/products/1/edit"}) {
            mvc.perform(get(url).session(session)).andExpect(status().isForbidden());
        }
        for (String url : new String[]{"/products", "/inventory/restock", "/products/1/edit", "/products/1/deactivate"}) {
            mvc.perform(post(url).session(session).with(csrf())).andExpect(status().isForbidden());
        }
    }

    /**
     * TV3-08 – Đăng xuất và hủy phiên (FR-01).
     * Thiếu mã CSRF phải trả về 403. Đăng xuất hợp lệ phải hủy phiên cũ và yêu cầu đăng nhập lại.
     * D04: H2 LT-08 · MySQL LT-52.
     */
    @Test
    void logoutInvalidatesSessionAndRequiresCsrf() throws Exception {
        var session = login("staff2", "STAFF");
        mvc.perform(get("/login").session(session)).andExpect(redirectedUrl("/"));
        mvc.perform(post("/logout").session(session)).andExpect(status().isForbidden());
        mvc.perform(post("/logout").session(session).with(csrf()))
                .andExpect(redirectedUrl("/login?logout")).andExpect(unauthenticated());
        assertThat(session.isInvalid()).isTrue();
        mvc.perform(get("/")).andExpect(redirectedUrlPattern("**/login"));
    }

    /**
     * TV3-01 – Khởi tạo lại tài khoản mẫu (FR-01).
     * Khởi tạo lại dữ liệu mẫu phải giữ ID của staff và không để lộ mật khẩu gốc trong chuỗi đã lưu.
     * D04: H2 LT-01 · MySQL LT-45.
     */
    @Test
    void demoAccountsAreNotOverwrittenAndPasswordsAreHashed() {
        var existing = accounts.findByUsername("staff").orElseThrow();
        demoAccounts.initialize();
        var current = accounts.findByUsername("staff").orElseThrow();
        assertThat(current.getId()).isEqualTo(existing.getId());
        assertThat(current.getPassword().toString()).doesNotContain("test-only-password");
    }
}

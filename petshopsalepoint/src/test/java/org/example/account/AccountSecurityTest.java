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

    @Test
    void guestMustLogin() throws Exception {
        mvc.perform(get("/login")).andExpect(status().isOk()).andExpect(content().string(containsString("_csrf")));
        for (String url : new String[]{"/", "/inventory", "/orders", "/cart"}) {
            mvc.perform(get(url)).andExpect(redirectedUrlPattern("**/login"));
        }
    }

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

    @Test
    void badPasswordDoesNotStartAuthenticatedSession() throws Exception {
        mvc.perform(post("/login").with(csrf()).param("username", "manager").param("password", "wrong"))
                .andExpect(unauthenticated()).andExpect(redirectedUrl("/login?error"));
        mvc.perform(get("/login?error")).andExpect(content().string(containsString("Không thể đăng nhập")));
    }

    @Test
    @Transactional
    void disabledAccountCannotLogin() throws Exception {
        var staff = accounts.findByUsername("staff2").orElseThrow();
        accounts.disable(staff.getId());
        mvc.perform(post("/login").with(csrf()).param("username", "staff2")
                        .param("password", "test-only-password"))
                .andExpect(unauthenticated()).andExpect(redirectedUrl("/login?error"));
    }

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

    @Test
    void demoAccountsAreNotOverwrittenAndPasswordsAreHashed() {
        var existing = accounts.findByUsername("staff").orElseThrow();
        demoAccounts.initialize();
        var current = accounts.findByUsername("staff").orElseThrow();
        assertThat(current.getId()).isEqualTo(existing.getId());
        assertThat(current.getPassword().toString()).doesNotContain("test-only-password");
    }
}

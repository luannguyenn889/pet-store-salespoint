package org.example.config;

import org.salespointframework.core.DataInitializer;
import org.salespointframework.useraccount.Password.UnencryptedPassword;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("demo")
class DemoAccounts implements DataInitializer {
    private final UserAccountManagement accounts;
    private final UnencryptedPassword password;

    DemoAccounts(@Qualifier("persistentUserAccountManagement") UserAccountManagement accounts,
                 @Value("${demo.password}") String password) {
        this.accounts = accounts;
        this.password = UnencryptedPassword.of(password);
    }

    @Override
    public void initialize() {
        create("manager", "MANAGER");
        create("staff", "STAFF");
        create("staff2", "STAFF");
    }

    private void create(String username, String role) {
        if (accounts.findByUsername(username).isEmpty()) {
            accounts.create(username, password, Role.of(role));
        }
    }
}

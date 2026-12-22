package org.example.account;

import org.salespointframework.useraccount.AuthenticationManagement;
import org.salespointframework.useraccount.UserAccount;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

@Service
public class CurrentUserService {
    private final AuthenticationManagement authentication;

    public CurrentUserService(
            @Qualifier("springSecurityAuthenticationManagement") AuthenticationManagement authentication) {
        this.authentication = authentication;
    }

    @PreAuthorize("hasAnyRole('MANAGER', 'STAFF')")
    public UserAccount requireCurrentUser() {
        return authentication.getCurrentUser()
                .orElseThrow(() -> new AccessDeniedException("Không tìm thấy tài khoản đang đăng nhập."));
    }
}

package org.example.config;

import java.io.IOException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

final class LoginValidationFilter extends OncePerRequestFilter {
    private static final AntPathRequestMatcher LOGIN = new AntPathRequestMatcher("/login", "POST");

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !LOGIN.matches(request);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        boolean missingUsername = !StringUtils.hasText(request.getParameter("username"));
        boolean missingPassword = !StringUtils.hasLength(request.getParameter("password"));
        if (missingUsername || missingPassword) {
            String missing = missingUsername && missingPassword ? "both" : missingUsername ? "username" : "password";
            response.sendRedirect(request.getContextPath() + "/login?missing=" + missing);
            return;
        }
        chain.doFilter(request, response);
    }
}

package org.example.config;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    @Order(1) // Apply the shop rules before the Salespoint default chain.
    SecurityFilterChain shopSecurity(HttpSecurity http, UserDetailsService users) throws Exception {
        return http.userDetailsService(users)
                .authorizeHttpRequests(auth -> auth
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers("/login", "/css/**", "/error").permitAll()
                        .requestMatchers("/products/new", "/products/*/edit", "/inventory/restock")
                            .hasRole("MANAGER")
                        .requestMatchers(HttpMethod.GET, "/", "/products", "/products/*", "/inventory", "/orders", "/orders/*")
                            .hasAnyRole("MANAGER", "STAFF")
                        .requestMatchers(HttpMethod.POST, "/products", "/products/*/edit", "/products/*/deactivate", "/products/*/reactivate")
                            .hasRole("MANAGER")
                        .requestMatchers("/cart", "/cart/**", "/checkout").hasRole("STAFF")
                        .anyRequest().denyAll())
                .addFilterBefore(new LoginValidationFilter(), UsernamePasswordAuthenticationFilter.class)
                .formLogin(login -> login.loginPage("/login")
                        .defaultSuccessUrl("/", true).failureUrl("/login?error").permitAll())
                .logout(logout -> logout.logoutSuccessUrl("/login?logout")
                        .invalidateHttpSession(true).clearAuthentication(true).permitAll())
                .build();
    }
}

package com.example.Sale_system.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http.authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/error", "/auth/login", "/auth/register", "/assets/**", "/uploads/**").permitAll()
                .requestMatchers("/admin/**", "/customers/**", "/dashboard/orders/revenue").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/dashboard/support/**", "/dashboard/products/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/dashboard/products/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/dashboard/products").hasRole("ADMIN")
                .requestMatchers("/dashboard/**", "/customer-dashboard").hasAnyRole("CUSTOMER", "ADMIN")
                .anyRequest().denyAll())
            .formLogin(login -> login.loginPage("/auth/login")
                .successHandler((req, res, auth) -> res.sendRedirect(auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))
                    ? "/admin/dashboard" : "/dashboard/products"))
                .failureUrl("/auth/login?error"))
            .logout(logout -> logout.logoutUrl("/auth/logout").logoutSuccessUrl("/auth/login"))
            .build();
    }
}

package com.example.demo.security;

import java.io.IOException;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
            .authorizeHttpRequests(auth -> auth

                
                .requestMatchers("/login", "/register",
                        "/error", "/error/**",
                        "/css/**", "/js/**", "/images/**").permitAll()

                
                .requestMatchers("/admin/**", "/students/**").hasRole("ADMIN")
                .requestMatchers("/teacher/**").hasRole("TEACHER")
                .requestMatchers("/student/**").hasRole("STUDENT")

                
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .successHandler(this::redirectByRole)
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            );

        return http.build();
    }

   
    private void redirectByRole(HttpServletRequest request,
                                HttpServletResponse response,
                                Authentication authentication) throws IOException {

        String target;
        if (hasRole(authentication, "ROLE_ADMIN")) {
            target = "/students";
        } else if (hasRole(authentication, "ROLE_STUDENT")) {
            target = "/student/dashboard";
        } else if (hasRole(authentication, "ROLE_TEACHER")) {
            target = "/teacher/dashboard";
        } else {
            target = "/login?error";
        }
        response.sendRedirect(request.getContextPath() + target);
    }

    private boolean hasRole(Authentication authentication, String role) {
        return authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals(role));
    }
}
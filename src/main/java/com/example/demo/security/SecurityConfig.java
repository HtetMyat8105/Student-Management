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

import com.example.demo.service.LoginAttemptService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final LoginAttemptService loginAttemptService;

    public SecurityConfig(LoginAttemptService loginAttemptService) {
        this.loginAttemptService = loginAttemptService;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http)
            throws Exception {

        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    "/login",
                    "/register",
                    "/forgot-password",
                    "/verify-otp",
                    "/reset-password",
                    "/error",
                    "/error/**",
                    "/css/**",
                    "/js/**",
                    "/images/**"
                ).permitAll()

                .requestMatchers(
                    "/admin/**",
                    "/students/**",
                    "/courses/**",
                    "/enrollments/**"
                ).hasRole("ADMIN")

                .requestMatchers("/teacher/**")
                    .hasRole("TEACHER")

                .requestMatchers("/student/**")
                    .hasRole("STUDENT")

                .anyRequest().authenticated()
            )

            .formLogin(form -> form
                .loginPage("/login")

                .successHandler((request, response, authentication) -> {

                    loginAttemptService.loginSucceeded(
                            authentication.getName());

                    redirectByRole(request, response, authentication);
                })

                .failureHandler((request, response, exception) -> {

                    String username = request.getParameter("username");

                    if (username != null && !username.isBlank()) {
                        loginAttemptService.loginFailed(username);
                        request.getSession().setAttribute(
                                "loginUsername", username);
                    }

                    response.sendRedirect(
                            request.getContextPath() + "/login?error");
                })

                .permitAll()
            )

            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            );

        return http.build();
    }

    private void redirectByRole(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication) throws IOException {

        response.sendRedirect(
                request.getContextPath()
                + LandingPage.pathFor(authentication)
        );
    }
}
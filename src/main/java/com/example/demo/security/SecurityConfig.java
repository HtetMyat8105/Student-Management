package com.example.demo.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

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

               
                .requestMatchers(
                        "/login",
                        "/register",
                        "/error",
                        "/error/**"
                ).permitAll()

                
                .requestMatchers(
                        HttpMethod.POST,
                        "/students/delete/**"
                ).hasRole("ADMIN")

               
                .requestMatchers("/admin/**").hasRole("ADMIN")

               
                .anyRequest().authenticated()
            )


    .formLogin(form -> form
    .loginPage("/login")
    .successHandler((request, response, authentication) -> {

        String role = authentication.getAuthorities()
                .stream()
                .findFirst()
                .map(authority -> authority.getAuthority())
                .orElse("");

        if ("ROLE_ADMIN".equals(role)) {
            response.sendRedirect("/students");
        } 
        else if ("ROLE_STUDENT".equals(role)) {
            response.sendRedirect("/student/dashboard");
        } 
        else if ("ROLE_TEACHER".equals(role)) {
            response.sendRedirect("/teacher/dashboard");
        } 
        else {
            response.sendRedirect("/login?error");
        }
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
}
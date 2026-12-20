
package com.example.demo.security;

import org.springframework.security.core.Authentication;

public final class LandingPage {

    private LandingPage() {
    }

    public static String pathFor(Authentication authentication) {

        if (authentication == null) {
            return "/login";
        }

        if (hasRole(authentication, "ROLE_ADMIN")) {
            return "/admin";
        }

        if (hasRole(authentication, "ROLE_STUDENT")) {
            return "/student/dashboard";
        }

        if (hasRole(authentication, "ROLE_TEACHER")) {
            return "/teacher/dashboard";
        }

        return "/login?error";
    }

    private static boolean hasRole(Authentication authentication, String role) {

        return authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals(role));

    }
}

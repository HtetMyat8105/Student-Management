package com.example.demo.config;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class CurrentUserAdvice {

    private Authentication current() {
        Authentication a =
                SecurityContextHolder.getContext().getAuthentication();

        if (a == null || !a.isAuthenticated()
                || a instanceof AnonymousAuthenticationToken) {
            return null;
        }

        return a;
    }

    @ModelAttribute("currentUser")
    public String currentUser() {
        Authentication a = current();
        return a == null ? null : a.getName();
    }

    @ModelAttribute("isAdmin")
    public boolean isAdmin() {
        Authentication a = current();

        return a != null && a.getAuthorities().stream()
                .anyMatch(g -> g.getAuthority().equals("ROLE_ADMIN"));
    }

    @ModelAttribute("currentRole")
    public String currentRole() {
        Authentication a = current();

        if (a == null) {
            return null;
        }

        return a.getAuthorities().stream()
                .findFirst()
                .map(g -> g.getAuthority().replace("ROLE_", ""))
                .orElse("USER");
    }
}
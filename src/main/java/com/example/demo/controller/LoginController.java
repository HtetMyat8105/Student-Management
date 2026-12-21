package com.example.demo.controller;

import java.time.Duration;
import java.time.LocalDateTime;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.demo.model.AppUser;
import com.example.demo.repository.UserRepository;

import jakarta.servlet.http.HttpSession;

@Controller
public class LoginController {

    private final UserRepository userRepository;

    public LoginController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/login")
    public String login(HttpSession session, Model model) {

        String username =
                (String) session.getAttribute("loginUsername");

        if (username != null) {

            AppUser user = userRepository
                    .findByUsername(username)
                    .orElse(null);

            if (user != null &&
                    user.getAccountLockedUntil() != null) {

                long seconds = Duration.between(
                        LocalDateTime.now(),
                        user.getAccountLockedUntil()
                ).getSeconds();

                if (seconds > 0) {
                    model.addAttribute(
                            "remainingSeconds", seconds);
                }
            }
        }

        return "login";
    }
}
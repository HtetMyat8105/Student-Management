package com.example.demo.service.impl;

import java.util.Locale;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.model.AppUser;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.PasswordResetService;

@Service
public class PasswordResetServiceImpl
        implements PasswordResetService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public PasswordResetServiceImpl(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void resetPassword(
            String email, String newPassword) {

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "Email is required.");
        }

        if (newPassword == null || newPassword.length() < 8
                || newPassword.getBytes(
                    java.nio.charset.StandardCharsets.UTF_8
                ).length > 72) {

            throw new IllegalArgumentException(
                    "Password must be at least 8 characters "
                    + "and at most 72 UTF-8 bytes.");
        }

        String normalizedEmail =
                email.trim().toLowerCase(Locale.ROOT);

        AppUser user = userRepository
                .findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Unable to reset password."));

        if (!user.isEnabled()) {
            throw new IllegalStateException(
                    "Account is disabled.");
        }

        user.setPassword(
                passwordEncoder.encode(newPassword));

        userRepository.save(user);
    }
}
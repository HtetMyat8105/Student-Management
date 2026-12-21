package com.example.demo.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.model.AppUser;
import com.example.demo.repository.UserRepository;

@Service
public class LoginAttemptService {

    private static final int MAX_ATTEMPTS = 5;
    private static final int LOCK_MINUTES = 15;

    private final UserRepository userRepository;

    public LoginAttemptService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public void loginFailed(String username) {

        userRepository.findByUsername(username).ifPresent(user -> {

            LocalDateTime now = LocalDateTime.now();

            // Already locked: do not extend lock time
            if (user.getAccountLockedUntil() != null) {

                if (user.getAccountLockedUntil().isAfter(now)) {
                    return;
                }

                // Lock expired
                user.setAccountLockedUntil(null);
                user.setFailedLoginAttempts(0);
            }

            int attempts = user.getFailedLoginAttempts() + 1;

            user.setFailedLoginAttempts(attempts);

            if (attempts >= MAX_ATTEMPTS) {
                user.setAccountLockedUntil(
                        now.plusMinutes(LOCK_MINUTES));
            }

            userRepository.save(user);
        });
    }

    @Transactional
    public void loginSucceeded(String username) {

        userRepository.findByUsername(username).ifPresent(user -> {

            user.setFailedLoginAttempts(0);
            user.setAccountLockedUntil(null);

            userRepository.save(user);
        });
    }
}
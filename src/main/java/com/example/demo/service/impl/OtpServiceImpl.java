package com.example.demo.service.impl;

import java.security.SecureRandom;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.demo.service.EmailService;
import com.example.demo.service.OtpService;

@Service
public class OtpServiceImpl implements OtpService {

    private static final long OTP_EXPIRY_MS = 5 * 60 * 1000L;
    private static final long RESEND_DELAY_MS = 60 * 1000L;
    private static final int MAX_ATTEMPTS = 5;

    private final SecureRandom random = new SecureRandom();

    private final Map<String, OtpEntry> otpStore =
            new ConcurrentHashMap<>();

    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;

    public OtpServiceImpl(
            EmailService emailService,
            PasswordEncoder passwordEncoder) {

        this.emailService = emailService;
        this.passwordEncoder = passwordEncoder;
    }

    private static class OtpEntry {

        private final String hash;
        private final long createdAt;
        private int attempts;

        private OtpEntry(String hash, long createdAt) {
            this.hash = hash;
            this.createdAt = createdAt;
            this.attempts = 0;
        }
    }

    @Override
    public synchronized void sendOtp(String email) {

        String key = email.trim().toLowerCase(Locale.ROOT);
        long now = System.currentTimeMillis();

        OtpEntry existing = otpStore.get(key);

        if (existing != null
                && now - existing.createdAt < RESEND_DELAY_MS) {
            throw new IllegalStateException(
                    "Please wait 60 seconds before requesting another OTP.");
        }

        // Remove expired entries
        otpStore.entrySet().removeIf(entry ->
                now - entry.getValue().createdAt >= OTP_EXPIRY_MS);

        String otp = String.format(
                Locale.ROOT, "%06d", random.nextInt(1000000));

        String hash = passwordEncoder.encode(otp);

        // Send email before saving the new OTP
        emailService.sendOtpEmail(key, otp);

        otpStore.put(key, new OtpEntry(
                hash, System.currentTimeMillis()));
    }

    @Override
    public synchronized boolean verifyOtp(String email, String otp) {

        String key = email.trim().toLowerCase(Locale.ROOT);
        OtpEntry entry = otpStore.get(key);

        if (entry == null) {
            return false;
        }

        if (System.currentTimeMillis() - entry.createdAt
                >= OTP_EXPIRY_MS) {
            otpStore.remove(key);
            return false;
        }

        if (entry.attempts >= MAX_ATTEMPTS) {
            return false;
        }

        entry.attempts++;

        if (otp == null || !otp.matches("[0-9]{6}")) {
            return false;
        }

        if (!passwordEncoder.matches(otp, entry.hash)) {
            return false;
        }

        otpStore.remove(key);

        return true;
    }
}
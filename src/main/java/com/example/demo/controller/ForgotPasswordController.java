package com.example.demo.controller;

import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.mail.MailException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.example.demo.model.AppUser;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.OtpService;
import com.example.demo.service.PasswordResetService;

import jakarta.servlet.http.HttpSession;

@Controller
public class ForgotPasswordController {

    private static final Logger log =
            LoggerFactory.getLogger(ForgotPasswordController.class);

    private final UserRepository userRepository;
    private final OtpService otpService;
    private final PasswordResetService passwordResetService;

    public ForgotPasswordController(
            UserRepository userRepository,
            OtpService otpService,
            PasswordResetService passwordResetService) {

        this.userRepository = userRepository;
        this.otpService = otpService;
        this.passwordResetService = passwordResetService;
    }

    // Step 1: Forgot Password Page
    @GetMapping("/forgot-password")
    public String forgotPasswordPage() {
        return "forgot-password";
    }

    // Step 2: Send OTP
    @PostMapping("/forgot-password")
    public String sendOtp(
            @RequestParam String email,
            HttpSession session,
            Model model) {

        String normalizedEmail =
                email.trim().toLowerCase(Locale.ROOT);

        session.removeAttribute("resetVerifiedEmail");
        session.removeAttribute("resetVerifiedUntil");

        session.setAttribute(
                "resetPendingEmail", normalizedEmail);

        AppUser user = userRepository
                .findByEmailIgnoreCase(normalizedEmail)
                .orElse(null);

        if (user != null && user.isEnabled()) {

            try {
                otpService.sendOtp(normalizedEmail);

                log.info("OTP email send completed.");

            } catch (IllegalStateException | MailException ex) {

                log.error("OTP sending failed. Error type: {}",
                        ex.getClass().getSimpleName());

                if (ex.getCause() != null) {
                    log.error("Root cause type: {}",
                            ex.getCause().getClass().getSimpleName());
                }
            }

        } else {

            log.warn("Password reset account not found or disabled.");
        }

        model.addAttribute("message",
                "If the account exists, an OTP will be sent.");

        return "verify-otp";
    }

    // Step 3: Verify OTP Page
    @GetMapping("/verify-otp")
    public String verifyOtpPage(HttpSession session) {

        if (session.getAttribute("resetPendingEmail") == null) {
            return "redirect:/forgot-password";
        }

        return "verify-otp";
    }

    // Step 4: Verify OTP
    @PostMapping("/verify-otp")
    public String verifyOtp(
            @RequestParam String otp,
            HttpSession session,
            Model model) {

        String email = (String)
                session.getAttribute("resetPendingEmail");

        if (email == null) {
            return "redirect:/forgot-password";
        }

        if (!otpService.verifyOtp(email, otp)) {

            model.addAttribute("error",
                    "Invalid or expired OTP.");

            return "verify-otp";
        }

        session.removeAttribute("resetPendingEmail");

        session.setAttribute("resetVerifiedEmail", email);

        // Allow password reset for 5 minutes
        session.setAttribute("resetVerifiedUntil",
                System.currentTimeMillis() + 300000L);

        return "redirect:/reset-password";
    }

    // Step 5: Reset Password Page
    @GetMapping("/reset-password")
    public String resetPasswordPage(HttpSession session) {

        if (!canResetPassword(session)) {
            return "redirect:/forgot-password";
        }

        return "reset-password";
    }

    // Step 6: Save New Password
    @PostMapping("/reset-password")
    public String resetPassword(
            @RequestParam String password,
            @RequestParam String confirmPassword,
            HttpSession session,
            Model model) {

        if (!canResetPassword(session)) {
            return "redirect:/forgot-password";
        }

        if (!password.equals(confirmPassword)) {

            model.addAttribute("error",
                    "Passwords do not match.");

            return "reset-password";
        }

        String email = (String)
                session.getAttribute("resetVerifiedEmail");

        try {

            passwordResetService.resetPassword(email, password);

        } catch (IllegalArgumentException | IllegalStateException ex) {

            model.addAttribute("error", ex.getMessage());

            return "reset-password";
        }

        session.removeAttribute("resetVerifiedEmail");
        session.removeAttribute("resetVerifiedUntil");

        return "redirect:/login?resetSuccess";
    }

    // Check OTP verification session
    private boolean canResetPassword(HttpSession session) {

        Object email = session.getAttribute("resetVerifiedEmail");

        Object until = session.getAttribute("resetVerifiedUntil");

        return email instanceof String
                && until instanceof Long
                && System.currentTimeMillis() < (Long) until;
    }
}
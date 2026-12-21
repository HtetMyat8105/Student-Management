package com.example.demo.service.impl;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.example.demo.service.EmailService;

@Service
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    public EmailServiceImpl(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Override
    public void sendOtpEmail(String to, String otp) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(to);
        message.setSubject("University Portal - Password Reset OTP");

        message.setText(
            "Your password reset OTP is: " + otp
            + "\n\nThis OTP is valid for 5 minutes."
            + "\nDo not share this OTP with anyone."
        );

        mailSender.send(message);
    }
}
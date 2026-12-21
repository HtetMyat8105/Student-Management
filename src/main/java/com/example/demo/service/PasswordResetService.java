package com.example.demo.service;

public interface PasswordResetService {

    void resetPassword(String email, String newPassword);
}
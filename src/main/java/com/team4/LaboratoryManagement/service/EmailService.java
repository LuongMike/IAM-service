package com.team4.LaboratoryManagement.service;

public interface EmailService {
    void sendPasswordResetEmail(String to, String token);
}

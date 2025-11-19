package com.team4.LaboratoryManagement.service;

/**
 * Service interface for email operations.
 * Handles sending various types of emails, including password reset emails.
 */
public interface EmailService {
    /**
     * Sends a password reset email to the specified recipient.
     *
     * @param to the recipient's email address
     * @param token the password reset token to include in the email
     */
    void sendPasswordResetEmail(String to, String token);
}

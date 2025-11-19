package com.team4.LaboratoryManagement.service;

import com.nimbusds.jose.JOSEException;
import com.team4.LaboratoryManagement.dto.request.ChangePasswordRequest;
import com.team4.LaboratoryManagement.dto.request.ForgotPasswordRequest;
import com.team4.LaboratoryManagement.dto.request.LoginRequest;
import com.team4.LaboratoryManagement.dto.request.ResetPasswordRequest;
import com.team4.LaboratoryManagement.dto.response.LoginResponse;

import java.text.ParseException;

/**
 * Service interface for authentication and authorization operations.
 * Handles user login, logout, token refresh, password management,
 * and password reset functionality.
 */
public interface AuthenticationService {

    /**
     * Logs out a user by blacklisting their access token.
     *
     * @param token the access token to invalidate
     * @throws ParseException if the token cannot be parsed
     */
    void logout(String token) throws ParseException;

    /**
     * Authenticates a user with email and password.
     *
     * @param request the login request containing credentials
     * @return LoginResponse containing access and refresh tokens
     */
    LoginResponse login(LoginRequest request);

    /**
     * Changes a user's password.
     * Requires the current password for verification.
     *
     * @param userId the ID of the user changing their password
     * @param request the request containing current and new passwords
     */
    void changePassword(Long userId, ChangePasswordRequest request);

    /**
     * Refreshes an expired access token using a valid refresh token.
     *
     * @param refreshToken the refresh token to use for generating a new access token
     * @return LoginResponse containing the new access token
     * @throws ParseException if the token cannot be parsed
     * @throws JOSEException if there's an error during cryptographic operations
     */
    LoginResponse refreshToken(String refreshToken) throws ParseException, JOSEException;

    /**
     * Initiates the forgot password flow by sending a reset email.
     *
     * @param request the request containing the user's email address
     */
    void forgotPassword(ForgotPasswordRequest request);

    /**
     * Resets a user's password using a valid reset token.
     *
     * @param request the request containing the reset token and new password
     */
    void resetPassword(ResetPasswordRequest request);
}

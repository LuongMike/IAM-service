package com.team4.LaboratoryManagement.controller;

import com.nimbusds.jose.JOSEException;
import com.team4.LaboratoryManagement.dto.request.*;
import com.team4.LaboratoryManagement.dto.response.LoginResponse;
import com.team4.LaboratoryManagement.model.User;
import com.team4.LaboratoryManagement.repository.UserRepository;
import com.team4.LaboratoryManagement.service.AuthenticationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.text.ParseException;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthenticationController {
    private final AuthenticationService authenticationService;
    private final UserRepository userRepository;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        LoginResponse response = authenticationService.login(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(@RequestHeader("Authorization") String authHeader) throws ParseException {
        String token = authHeader.replace("Bearer", "").trim();
        authenticationService.logout(token);
        return ResponseEntity.ok("Logout successful");
    }

    @PutMapping("/change-pass")
    public ResponseEntity<String> changePassword(@RequestBody ChangePasswordRequest request, Authentication authentication){
        try {
            Long userId = Long.parseLong(authentication.getName());
            authenticationService.changePassword(userId, request);

            return ResponseEntity.ok("Change password successfully!");
        } catch (NumberFormatException e) {
            // Phòng trường hợp token bị lỗi subject không phải số
            return ResponseEntity.badRequest().body("Invalid User ID in token");
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<LoginResponse> refreshToken(@RequestBody RefreshTokenRequest request) throws ParseException, JOSEException {
        LoginResponse response = authenticationService.refreshToken(request.getRefreshToken());
        return ResponseEntity.ok(response);
    }


    @PostMapping("/forgot-password")
    public ResponseEntity<String> forgotPassword(@RequestBody ForgotPasswordRequest request){
        try {
            authenticationService.forgotPassword(request);
            return ResponseEntity.ok("If an account with this email exists, a password reset link has been sent.");
        } catch (RuntimeException e) {
            log.warn("Forgot password attempt for non-existent email: {}", request.getEmail());
            return ResponseEntity.ok("If an account with this email exists, a password reset link has been sent.");
        }
    }

    @PostMapping("/reset-password")
    public ResponseEntity<String> resetPassword(@RequestBody ResetPasswordRequest request){
        try {
            authenticationService.resetPassword(request);
            return ResponseEntity.ok("Password has been reset successfully.");
        } catch (RuntimeException e) {
            log.warn("Reset password failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}

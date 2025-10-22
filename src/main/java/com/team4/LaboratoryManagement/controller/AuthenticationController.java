package com.team4.LaboratoryManagement.controller;

import com.team4.LaboratoryManagement.dto.request.ChangePasswordRequest;
import com.team4.LaboratoryManagement.dto.request.LoginRequest;
import com.team4.LaboratoryManagement.dto.response.LoginResponse;
import com.team4.LaboratoryManagement.service.AuthenticationServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.text.ParseException;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthenticationController {
    private final AuthenticationServiceImpl authenticationServiceImpl;

    @PostMapping("/login")
    LoginResponse login(@RequestBody LoginRequest request){
        return authenticationServiceImpl.login(request);
    }

    @PostMapping("/logout")
    void logout(@RequestHeader("Authorization") String authHeader) throws ParseException {
        String token = authHeader.replace("Bearer","").trim();
        authenticationServiceImpl.logout(token);
    }

    @PutMapping("/change-pass")
    public ResponseEntity<String> changePassword(@RequestBody ChangePasswordRequest request, Authentication authentication){
        String email = authentication.getName();
        authenticationServiceImpl.changePassword(email, request);
        return ResponseEntity.ok("Change password successfully!");
    }

}

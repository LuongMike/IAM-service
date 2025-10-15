package com.example.LaboratoryManagement.controller;

import com.example.LaboratoryManagement.dto.request.LoginRequest;
import com.example.LaboratoryManagement.dto.respone.LoginResponse;
import com.example.LaboratoryManagement.service.AuthenticationServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.text.ParseException;

@RestController
@RequiredArgsConstructor
public class AuthenticationController {
    private final AuthenticationServiceImpl authenticationServiceImpl;

    @PostMapping("/auth/login")
    LoginResponse login(@RequestBody LoginRequest request){
        return authenticationServiceImpl.login(request);
    }

    @PostMapping("/auth/logout")
    void logout(@RequestHeader("Authorization") String authHeader) throws ParseException {
        String token = authHeader.replace("Bearer","").trim();
        authenticationServiceImpl.logout(token);
    }

}

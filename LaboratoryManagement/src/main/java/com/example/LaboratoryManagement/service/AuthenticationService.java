package com.example.LaboratoryManagement.service;

import com.example.LaboratoryManagement.dto.request.LoginRequest;
import com.example.LaboratoryManagement.dto.respone.LoginResponse;

import java.text.ParseException;

public interface AuthenticationService {
    LoginResponse login(LoginRequest request);
    void logout(String token) throws ParseException;
}

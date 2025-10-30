package com.team4.LaboratoryManagement.service;

import com.nimbusds.jose.JOSEException;
import com.team4.LaboratoryManagement.dto.request.ChangePasswordRequest;
import com.team4.LaboratoryManagement.dto.request.LoginRequest;
import com.team4.LaboratoryManagement.dto.response.LoginResponse;

import java.text.ParseException;

public interface AuthenticationService {
    void logout(String token) throws ParseException;
    LoginResponse login(LoginRequest request);
    void changePassword(String email, ChangePasswordRequest request);
    LoginResponse refreshToken(String refreshToken) throws ParseException, JOSEException;
}

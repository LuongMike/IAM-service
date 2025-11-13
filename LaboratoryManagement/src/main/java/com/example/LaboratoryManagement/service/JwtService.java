package com.example.LaboratoryManagement.service;

import com.example.LaboratoryManagement.dto.JwtInfo;
import com.example.LaboratoryManagement.dto.TokenPayload;
import com.example.LaboratoryManagement.model.User;
import com.nimbusds.jose.JOSEException;

import java.text.ParseException;

public interface JwtService {
    TokenPayload generateAccessToken(User user);
    TokenPayload generateRefreshToken(User user);
    boolean verifyToken(String token) throws ParseException, JOSEException;
    JwtInfo parseToken(String token) throws ParseException;
}

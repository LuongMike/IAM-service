package com.team4.LaboratoryManagement.service;

import com.nimbusds.jose.JOSEException;
import com.team4.LaboratoryManagement.dto.JwtInfo;
import com.team4.LaboratoryManagement.dto.TokenPayload;
import com.team4.LaboratoryManagement.model.User;

import java.text.ParseException;

public interface JwtService {
    TokenPayload generateAccessToken(User user);
    TokenPayload generateRefreshToken(User user);

    boolean verifyToken(String token) throws ParseException, JOSEException;
    boolean verifyToken(String token, boolean checkBlacklist) throws ParseException, JOSEException;
    JwtInfo parseToken(String token) throws ParseException;
}

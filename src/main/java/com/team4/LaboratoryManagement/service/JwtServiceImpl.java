package com.team4.LaboratoryManagement.service;

import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.team4.LaboratoryManagement.dto.JwtInfo;
import com.team4.LaboratoryManagement.dto.TokenPayload;
import com.team4.LaboratoryManagement.model.BlacklistedAccessToken;
import com.team4.LaboratoryManagement.model.User;
import com.team4.LaboratoryManagement.repository.BlacklistedAccessTokenRepository;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class JwtServiceImpl implements JwtService{

    @Value("${jwt.secret-key}")
    private String secretKey;

    private final BlacklistedAccessTokenRepository blacklistedAccessTokenRepository;

    @Override
    public TokenPayload generateAccessToken(User user){
        Date issueTime = new Date();
        Date expiredTime = Date.from(issueTime.toInstant().plus(30, ChronoUnit.MINUTES));
        String roleCode = user.getRole().getRoleCode();

        JWTClaimsSet.Builder claimsBuilder = new JWTClaimsSet.Builder()
                .subject(String.valueOf(user.getId()))
                .issueTime(issueTime)
                .expirationTime(expiredTime)
                .claim("roles", java.util.Collections.singletonList(roleCode));

        return generateToken(claimsBuilder, expiredTime);
    }

    @Override
    public TokenPayload generateRefreshToken(User user){
        Date issueTime = new Date();
        Date expiredTime = Date.from(issueTime.toInstant().plus(14, ChronoUnit.DAYS));

        JWTClaimsSet.Builder claimsBuilder = new JWTClaimsSet.Builder()
                .subject(String.valueOf(user.getId()))
                .issueTime(issueTime)
                .expirationTime(expiredTime);

        return generateToken(claimsBuilder, expiredTime);
    }

    private TokenPayload generateToken(JWTClaimsSet.Builder claimsBuilder, Date expiredTime) {
        String jwtId = UUID.randomUUID().toString();
        JWTClaimsSet claimsSet = claimsBuilder.jwtID(jwtId).build();

        JWSHeader header = new JWSHeader(JWSAlgorithm.HS512);
        Payload payload = new Payload(claimsSet.toJSONObject());
        JWSObject jwsObject = new JWSObject(header, payload);

        try {
            jwsObject.sign(new MACSigner(secretKey));
        } catch (JOSEException e) {
            throw new RuntimeException("Failed to sign JWT token", e);
        }

        String token = jwsObject.serialize();
        return TokenPayload.builder()
                .token(token)
                .jwtId(jwtId)
                .expiredTime(expiredTime)
                .build();
    }

    @Override
    public boolean verifyToken(String token) throws ParseException, JOSEException {
        // Mặc định là kiểm tra blacklist (dành cho Access Token)
        return verifyToken(token, true);
    }


    @Override
    public boolean verifyToken(String token, boolean checkBlacklist) throws ParseException, JOSEException {
        SignedJWT signedJWT = SignedJWT.parse(token);

        Date expirationTime = signedJWT.getJWTClaimsSet().getExpirationTime();
        if (expirationTime.before(new Date())) {
            return false; // Hết hạn
        }

        if (checkBlacklist) {
            String jwtId = signedJWT.getJWTClaimsSet().getJWTID();
            if (jwtId == null){
                throw new RuntimeException("Token not has id!");
            }

            // SỬA: Chỉ kiểm tra trong BlacklistedAccessTokenRepository (Redis)
            Optional<BlacklistedAccessToken> byId = blacklistedAccessTokenRepository.findById(jwtId);
            if (byId.isPresent()){
                return false; // Token đã bị logout (blacklisted)
            }
        }

        // Xác thực chữ ký
        return signedJWT.verify(new MACVerifier(secretKey));
    }

    @Override
    public JwtInfo parseToken(String token) throws ParseException {
        SignedJWT signedJWT = SignedJWT.parse(token);
        String jwtId = signedJWT.getJWTClaimsSet().getJWTID();
        Date issueTime = signedJWT.getJWTClaimsSet().getIssueTime();
        Date expiredTime = signedJWT.getJWTClaimsSet().getExpirationTime();

        return JwtInfo.builder()
                .jwtId(jwtId)
                .issueTime(issueTime)
                .expiredTime(expiredTime)
                .build();
    }
}
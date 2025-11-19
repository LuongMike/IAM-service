package com.team4.LaboratoryManagement.service;

import com.nimbusds.jose.JOSEException;
import com.team4.LaboratoryManagement.dto.JwtInfo;
import com.team4.LaboratoryManagement.dto.TokenPayload;
import com.team4.LaboratoryManagement.model.User;

import java.text.ParseException;

/**
 * Service interface for JWT (JSON Web Token) operations.
 * Handles token generation, verification, and parsing for authentication.
 * Supports both access tokens (short-lived) and refresh tokens (long-lived).
 */
public interface JwtService {

    /**
     * Generates a JWT access token for the given user.
     * Access tokens are short-lived (typically 30 minutes) and contain user roles.
     *
     * @param user the user to generate the token for
     * @return TokenPayload containing the generated token, JWT ID, and expiration time
     */
    TokenPayload generateAccessToken(User user);

    /**
     * Generates a JWT refresh token for the given user.
     * Refresh tokens are long-lived (typically 14 days) and used to obtain new access tokens.
     *
     * @param user the user to generate the token for
     * @return TokenPayload containing the generated token, JWT ID, and expiration time
     */
    TokenPayload generateRefreshToken(User user);

    /**
     * Verifies the validity of a JWT token.
     * By default, checks both signature validity and blacklist status.
     *
     * @param token the JWT token string to verify
     * @return true if the token is valid, false otherwise
     * @throws ParseException if the token cannot be parsed
     * @throws JOSEException if there's an error during cryptographic operations
     */
    boolean verifyToken(String token) throws ParseException, JOSEException;

    /**
     * Verifies the validity of a JWT token with optional blacklist checking.
     *
     * @param token the JWT token string to verify
     * @param checkBlacklist whether to check if the token is blacklisted
     * @return true if the token is valid, false otherwise
     * @throws ParseException if the token cannot be parsed
     * @throws JOSEException if there's an error during cryptographic operations
     */
    boolean verifyToken(String token, boolean checkBlacklist) throws ParseException, JOSEException;

    /**
     * Parses a JWT token and extracts its claims without verifying the signature.
     * Use this method when you need to inspect token contents before verification.
     *
     * @param token the JWT token string to parse
     * @return JwtInfo containing the token's JWT ID, issue time, and expiration time
     * @throws ParseException if the token cannot be parsed
     */
    JwtInfo parseToken(String token) throws ParseException;
}

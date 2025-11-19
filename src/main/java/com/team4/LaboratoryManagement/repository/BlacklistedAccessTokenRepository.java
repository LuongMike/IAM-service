package com.team4.LaboratoryManagement.repository;

import com.team4.LaboratoryManagement.model.BlacklistedAccessToken;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for BlacklistedAccessToken operations.
 * Stores blacklisted JWT access tokens in Redis with automatic expiration.
 * Used to invalidate tokens on logout or when security compromises are detected.
 * Extends CrudRepository as Redis operations don't require full JPA functionality.
 */
@Repository
public interface BlacklistedAccessTokenRepository extends CrudRepository<BlacklistedAccessToken, String> {
    // Redis-based repository with automatic TTL management
    // No additional methods needed - existsById() checks if token is blacklisted
}

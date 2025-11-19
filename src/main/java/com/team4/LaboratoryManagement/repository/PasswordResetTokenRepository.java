package com.team4.LaboratoryManagement.repository;

import com.team4.LaboratoryManagement.model.PasswordResetToken;
import com.team4.LaboratoryManagement.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Repository interface for PasswordResetToken entity operations.
 * Manages password reset tokens for user account recovery.
 * Provides methods to find tokens and clean up expired entries.
 */
public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {
    /**
     * Finds a password reset token by its token string.
     *
     * @param token the token string to search for
     * @return Optional containing the token if found, empty otherwise
     */
    Optional<PasswordResetToken> findByToken(String token);

    /**
     * Finds a password reset token by user.
     *
     * @param user the user to search for
     * @return Optional containing the token if found, empty otherwise
     */
    Optional<PasswordResetToken> findByUser(User user);

    /**
     * Deletes all expired password reset tokens.
     * Should be called periodically to clean up old tokens.
     *
     * @param now the current date/time
     * @return number of deleted tokens
     */
    @Modifying
    @Query("DELETE FROM PasswordResetToken p WHERE p.expiryDate < :now")
    int deleteExpiredTokens(LocalDateTime now);
}

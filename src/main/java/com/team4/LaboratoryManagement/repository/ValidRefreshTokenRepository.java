package com.team4.LaboratoryManagement.repository;

import com.team4.LaboratoryManagement.model.User;
import com.team4.LaboratoryManagement.model.ValidRefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for ValidRefreshToken entity operations.
 * Manages refresh tokens for JWT authentication.
 * Supports token validation, revocation, and cleanup of expired tokens.
 */
@Repository
public interface ValidRefreshTokenRepository extends JpaRepository<ValidRefreshToken, Long> {

    /**
     * Finds a refresh token by its JWT ID.
     *
     * @param jwtId the JWT ID to search for
     * @return Optional containing the token if found, empty otherwise
     */
    Optional<ValidRefreshToken> findByJwtId(String jwtId);

    /**
     * Finds all refresh tokens for a specific user.
     *
     * @param user the user to search tokens for
     * @return list of refresh tokens
     */
    List<ValidRefreshToken> findAllByUser(User user);

    /**
     * Finds all valid (non-revoked, non-expired) tokens for a user.
     *
     * @param user the user to search tokens for
     * @param now the current date/time for expiration check
     * @return list of valid refresh tokens
     */
    @Query("SELECT v FROM ValidRefreshToken v WHERE v.user = :user AND v.revoked = false AND v.expiredTime > :now")
    List<ValidRefreshToken> findValidTokensByUser(@Param("user") User user, @Param("now") LocalDateTime now);

    /**
     * Deletes all refresh tokens for a specific user.
     * Used during logout or account deletion.
     *
     * @param user the user whose tokens should be deleted
     * @return number of deleted tokens
     */
    @Modifying
    @Query("DELETE FROM ValidRefreshToken v WHERE v.user = :user")
    int deleteAllByUser(@Param("user") User user);

    /**
     * Revokes all refresh tokens for a specific user.
     * Used during password change or security incidents.
     *
     * @param user the user whose tokens should be revoked
     * @return number of revoked tokens
     */
    @Modifying
    @Query("UPDATE ValidRefreshToken v SET v.revoked = true WHERE v.user = :user AND v.revoked = false")
    int revokeAllByUser(@Param("user") User user);

    /**
     * Deletes all expired refresh tokens.
     * Should be called periodically to clean up old tokens.
     *
     * @param now the current date/time
     * @return number of deleted tokens
     */
    @Modifying
    @Query("DELETE FROM ValidRefreshToken v WHERE v.expiredTime < :now")
    int deleteExpiredTokens(@Param("now") LocalDateTime now);
}

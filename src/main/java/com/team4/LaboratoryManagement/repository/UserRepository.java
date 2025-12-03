package com.team4.LaboratoryManagement.repository;

import com.team4.LaboratoryManagement.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for User entity operations.
 * Provides CRUD operations and custom queries for user management.
 * Extends JpaRepository for standard data access patterns.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long>, JpaSpecificationExecutor<User> {
    /**
     * Checks if a user with the given email exists.
     *
     * @param email the email to check
     * @return true if a user with the email exists, false otherwise
     */
    boolean existsByEmail(String email);

    /**
     * Finds a user by their email address.
     *
     * @param email the email to search for
     * @return Optional containing the user if found, empty otherwise
     */
    Optional<User> findByEmail(String email);

    /**
     * Checks if a user with the given phone number exists.
     *
     * @param phoneNumber the phone number to check
     * @return true if a user with the phone number exists, false otherwise
     */
    boolean existsByPhoneNumber(String phoneNumber);

    /**
     * Retrieves all activated users.
     *
     * @return list of activated users
     */
    List<User> findByActivatedTrue();

    /**
     * Retrieves all users with their roles eagerly fetched.
     *
     * @return list of all users with roles
     */
    @Query("SELECT u FROM User u LEFT JOIN FETCH u.role")
    List<User> findAllWithRoles();

    /**
     * Find active users whose last login was before the specified time.
     */
    List<User> findByActivatedTrueAndLastLoginDateBefore(LocalDateTime thresholdDate);
}

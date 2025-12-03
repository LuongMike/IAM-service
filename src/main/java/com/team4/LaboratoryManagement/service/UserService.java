package com.team4.LaboratoryManagement.service;

import com.team4.LaboratoryManagement.dto.request.UpdateRequest;
import com.team4.LaboratoryManagement.dto.request.UserRequest;
import com.team4.LaboratoryManagement.dto.response.UserResponse;
import com.team4.LaboratoryManagement.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;

import java.util.List;

/**
 * Service interface for user management operations.
 * Provides business logic for user CRUD operations, including
 * user creation, retrieval, updates, and soft deletion.
 */
public interface UserService {
    /**
     * Creates a new user in the system.
     *
     * @param request the user creation request containing user details
     * @return UserResponse containing the created user's information
     */
    UserResponse createUser(UserRequest request);

    /**
     * Retrieves a user by their ID.
     *
     * @param id the user ID to search for
     * @return UserResponse containing the user's information
     */
    UserResponse getUserById(Long id);

    /**
     * Updates a user's information.
     *
     * @param id the ID of the user to update
     * @param updateRequest the request containing updated user information
     * @return User the updated user entity
     */
    User updateInfo(Long id, UpdateRequest updateRequest);

    /**
     * Soft deletes a user by deactivating their account.
     * The user record is not removed from the database but marked as inactive.
     *
     * @param userId the ID of the user to soft delete
     */
    void softDeleteUser(Long userId);

    /**
     * Retrieves all activated users.
     *
     * @return list of activated users
     */
    List<User> getActivatedUser();

    // SỬA: Hỗ trợ pagination và search keyword
    Page<UserResponse> getAllUsers(String keyword, Pageable pageable);

    UserResponse getUserByEmail(String email);

    boolean isOwner(Authentication authentication, Long userId);
}

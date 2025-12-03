package com.team4.LaboratoryManagement.controller;

import com.team4.LaboratoryManagement.dto.request.UpdateRequest;
import com.team4.LaboratoryManagement.model.User;
import com.team4.LaboratoryManagement.dto.request.UserRequest;
import com.team4.LaboratoryManagement.dto.response.UserResponse;
import com.team4.LaboratoryManagement.model.User;
import com.team4.LaboratoryManagement.service.UserService;
import com.team4.LaboratoryManagement.service.UserServiceImpl;
import com.team4.LaboratoryManagement.utils.RoleUtils.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for user management operations.
 * Provides endpoints for CRUD operations on users with role-based access control.
 * Most endpoints require ADMIN role, except viewing and updating own profile.
 */
@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "User Management", description = "User management endpoints")
public class UserController {
    private final UserService userService;

    /**
     * Creates a new user (Admin only).
     *
     * @param userRequest user creation details
     * @return created user response
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/register")
    @Operation(summary = "Register new user", description = "Creates a new user account (Admin only)")
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody UserRequest userRequest) {
        log.info("User creation request received for email: {}", userRequest.getEmail());
        UserResponse response = userService.createUser(userRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/users/by-email")
    public ResponseEntity<ApiResponse<UserResponse>> getUserByEmail(@RequestParam String email) {
        UserResponse user = userService.getUserByEmail(email);
        return ResponseEntity.ok(new ApiResponse<>(200, "Success", user));
    }

    /**
     * Retrieves user information by ID.
     * Accessible by admin or the user themselves.
     *
     * @param id user ID
     * @return user details
     */
    @PreAuthorize("hasRole('ADMIN') or @userService.isOwner(authentication, #id)")
    @GetMapping("/users/{id}")
    @Operation(summary = "Get user by ID", description = "Retrieves user information")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long id) {
        log.info("Retrieving user with ID: {}", id);
        UserResponse user = userService.getUserById(id);
        return ResponseEntity.ok(user);
    }

    /**
     * Soft deletes a user (Admin only).
     * User is deactivated but not removed from database.
     *
     * @param id user ID to delete
     * @return success message
     */
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/users/{id}")
    @Operation(summary = "Delete user", description = "Soft deletes a user account (Admin only)")
    public ResponseEntity<String> deleteUser(@PathVariable Long id) {
        log.info("User deletion request for ID: {}", id);
        userService.softDeleteUser(id);
        return ResponseEntity.ok("User deactivated successfully");
    }

    /**
     * Updates user information.
     * Accessible by admin or the user themselves.
     *
     * @param id user ID to update
     * @param updateRequest updated user information
     * @return updated user
     */
    @PreAuthorize("hasRole('ADMIN') or @userService.isOwner(authentication, #id)")
    @PutMapping("/users/{id}")
    @Operation(summary = "Update user", description = "Updates user information")
    public ResponseEntity<User> updateInfo(
            @PathVariable Long id,
            @Valid @RequestBody UpdateRequest updateRequest) {
        log.info("User update request for ID: {}", id);

        User user = userService.updateInfo(id, updateRequest);
        return ResponseEntity.ok(user);
    }

    /**
     * Retrieves users with pagination, sorting and filtering (Admin only).
     * SRS 3.1.1.3 Requirement
     */
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @GetMapping("/users")
    @Operation(summary = "Get all users", description = "Retrieves users with pagination and search (Admin only)")
    public ResponseEntity<ApiResponse<Page<UserResponse>>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "fullName") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(required = false) String keyword
    ) {
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name())
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<UserResponse> users = userService.getAllUsers(keyword, pageable);

        return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK.value(), "Success", users));
    }

    /**
     * API lấy thông tin User hiện tại từ Token.
     * Endpoint thực tế: GET /api/auth/users/me
     */
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/users/me")
    @Operation(summary = "Get current user", description = "Retrieves current authenticated user information")
    // SỬA: Đổi kiểu trả về thành ApiResponse<UserResponse>
    public ResponseEntity<ApiResponse<UserResponse>> getCurrentUser() {
        String userIdStr = SecurityContextHolder.getContext().getAuthentication().getName();
        Long userId = Long.parseLong(userIdStr);

        UserResponse user = userService.getUserById(userId);

        // SỬA: Bọc user vào ApiResponse trước khi trả về
        ApiResponse<UserResponse> response = new ApiResponse<>(200, "Success", user);

        return ResponseEntity.ok(response);
    }
}
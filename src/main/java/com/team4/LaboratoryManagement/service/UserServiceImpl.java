package com.team4.LaboratoryManagement.service;

import com.team4.LaboratoryManagement.dto.request.UpdateRequest;
import com.team4.LaboratoryManagement.dto.request.UserRequest;
import com.team4.LaboratoryManagement.dto.response.UserResponse;
import com.team4.LaboratoryManagement.model.Role.Role;
import com.team4.LaboratoryManagement.model.User;
import com.team4.LaboratoryManagement.repository.Role.RoleRepository;
import com.team4.LaboratoryManagement.repository.UserRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of UserService for user management operations.
 * Handles user CRUD operations with proper transaction management,
 * validation, and audit logging.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final AuditLogService auditLogService;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public UserResponse createUser(UserRequest request){
        log.info("Creating new user with email: {}", request.getEmail());

        //validation
        if (userRepository.existsByEmail(request.getEmail())){
            log.warn("Attempt to create user with existing email: {}", request.getEmail());
            throw new IllegalArgumentException("Email already exists: " + request.getEmail());
        }

        if (request.getPhoneNumber() != null && userRepository.existsByPhoneNumber(request.getPhoneNumber())){
            log.warn("Attempt to create user with existing phone number: {}", request.getPhoneNumber());
            throw new IllegalArgumentException("Phone number already exists: " + request.getPhoneNumber());
        }

        if (!request.getPassword().equals(request.getConfirmPassword())) {
            log.warn("Password and confirm password do not match for email: {}", request.getEmail());
            throw new IllegalArgumentException("Password and confirm password do not match");
        }

        //find role
        Role role = roleRepository.findByRoleCode(request.getRoleName())
                .orElseThrow(() -> {
                    log.error("Role not found: {}", request.getRoleName());
                    return new IllegalArgumentException("Role not found: " + request.getRoleName());
                });

        //create user
        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .phoneNumber(request.getPhoneNumber())
                .identifyNumber(request.getIdentifyNumber())
                .gender(request.getGender())
                .age(request.getAge())
                .address(request.getAddress())
                .dateOfBirth(request.getDateOfBirth())
                .password(passwordEncoder.encode(request.getPassword()))
                .activated(true)
                .role(role)
                .build();

        userRepository.save(user);
        log.info("User created successfully with ID: {} and email: {}", user.getId(), user.getEmail());

        //audit log
        auditLogService.logAction(user,"REGISTER", "Register new account:" + user.getEmail());

        return mapToUserResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        log.debug("Fetching user by ID: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("User not found with ID: {}", id);
                    return new IllegalArgumentException("User not found with ID: " + id);
                });

        return mapToUserResponse(user);
    }

    @Override
    @Transactional
    public User updateInfo(Long id, UpdateRequest updateRequest) {
        log.info("Updating user info for ID: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("User not found with ID: {}", id);
                    return new IllegalArgumentException("User not found with ID: " + id);
                });


        // Update only provided fields
        if (updateRequest.getGender() != null && !updateRequest.getGender().equals(user.getGender())){
            user.setGender(updateRequest.getGender());
        }
        if (updateRequest.getFullName() != null && !updateRequest.getFullName().equals(user.getFullName())){
            user.setFullName(updateRequest.getFullName());
        }
        if (updateRequest.getPhoneNumber() != null && !updateRequest.getPhoneNumber().equals(user.getPhoneNumber())){
            // Check if new phone number already exists
            if (userRepository.existsByPhoneNumber(updateRequest.getPhoneNumber())) {
                throw new IllegalArgumentException("Phone number already exists: " + updateRequest.getPhoneNumber());
            }
            user.setPhoneNumber(updateRequest.getPhoneNumber());
        }
        if (updateRequest.getDateOfBirth() != null && !updateRequest.getDateOfBirth().equals(user.getDateOfBirth())){
            user.setDateOfBirth(updateRequest.getDateOfBirth());
        }
        if (updateRequest.getAddress() != null && !updateRequest.getAddress().equals(user.getAddress())){
            user.setAddress(updateRequest.getAddress());
        }
        if (updateRequest.getEmail() != null && !updateRequest.getEmail().equals(user.getEmail())){
            // Check if new email already exists
            if (userRepository.existsByEmail(updateRequest.getEmail())) {
                throw new IllegalArgumentException("Email already exists: " + updateRequest.getEmail());
            }
            user.setEmail(updateRequest.getEmail());
        }

        user = userRepository.save(user);
        log.info("User info updated successfully for ID: {}", id);

        return user;
    }

    @Override
    @Transactional
    public void softDeleteUser(Long userId) {
        log.info("Soft deleting user with ID: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    log.error("User not found with ID: {}", userId);
                    return new IllegalArgumentException("User not found with ID: " + userId);
                });

        user.setActivated(false);
        userRepository.save(user);

        log.info("User soft deleted successfully: {}", userId);
        auditLogService.logAction(user, "USER_DEACTIVATED", "User account deactivated: " + user.getEmail());
    }



    @Override
    @Transactional(readOnly = true)
    public List<User> getActivatedUser() {
        log.debug("Fetching all activated users");
        return userRepository.findByActivatedTrue();
    }

    // New Implementation for Pagination and Filtering
    @Override
    @Transactional(readOnly = true)
    public Page<UserResponse> getAllUsers(String keyword, Pageable pageable) {
        log.debug("Fetching users with keyword: {} and paging: {}", keyword, pageable);

        Specification<User> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Filter logic
            if (StringUtils.hasText(keyword)) {
                String likePattern = "%" + keyword.toLowerCase() + "%";
                Predicate namePredicate = criteriaBuilder.like(criteriaBuilder.lower(root.get("fullName")), likePattern);
                Predicate emailPredicate = criteriaBuilder.like(criteriaBuilder.lower(root.get("email")), likePattern);

                // Search OR (Name OR Email OR Phone)
                predicates.add(criteriaBuilder.or(namePredicate, emailPredicate));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };

        Page<User> usersPage = userRepository.findAll(spec, pageable);
        return usersPage.map(this::mapToUserResponse);
    }

    @Override
    public UserResponse getUserByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found with email: " + email));
        return mapToUserResponse(user);
    }

    /**
     * Maps a User entity to UserResponse DTO.
     * Handles lazy loading of role information.
     *
     * @param user the user entity to map
     * @return UserResponse DTO
     */
    private UserResponse mapToUserResponse(User user) {
        UserResponse response = UserResponse.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .identifyNumber(user.getIdentifyNumber())
                .gender(user.getGender())
                .age(user.getAge())
                .address(user.getAddress())
                .dateOfBirth(user.getDateOfBirth())
                .activated(user.getActivated())
                .build();

        // Handle lazy-loaded role
        if (user.getRole() != null) {
            response.setRoleName(user.getRole().getRoleName());
        }

        return response;
    }

    @Override
    public boolean isOwner(Authentication authentication, Long userId) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        Object principal = authentication.getPrincipal();

        // Vì User entity của bạn implements UserDetails
        if (principal instanceof User) {
            Long currentUserId = ((User) principal).getId();
            return currentUserId.equals(userId);
        }

        return false;
    }
}
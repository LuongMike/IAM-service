package com.team4.LaboratoryManagement.controller;

import com.team4.LaboratoryManagement.dto.request.UpdateRequest;
import com.team4.LaboratoryManagement.model.User;
import com.team4.LaboratoryManagement.dto.request.UserRequest;
import com.team4.LaboratoryManagement.dto.response.UserResponse;
import com.team4.LaboratoryManagement.model.User;
import com.team4.LaboratoryManagement.service.UserService;
import com.team4.LaboratoryManagement.service.UserServiceImpl;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class UserController {
    private final UserServiceImpl userServiceImpl;
    private final UserService userService;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/register")
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody UserRequest userRequest) {
        UserResponse response = userService.createUser(userRequest);
        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasRole('ADMIN') or @userService.isOwner(authentication, #id)")
    @GetMapping("/users/{id}")
    public ResponseEntity<UserResponse> getUserInfo(@PathVariable Long id) {
        UserResponse user = userService.getUserById(id);
        return ResponseEntity.ok(user);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/users/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable Long id) {
        userService.softDeleteUser(id);
        return ResponseEntity.ok("User soft deleted successfully");
    }

    @PreAuthorize("hasRole('ADMIN') or @userService.isOwner(authentication, #id)")
    @PutMapping("/users/{id}")
    public ResponseEntity<User> updateInfo(@PathVariable Long id, @RequestBody UpdateRequest update) {
        User user = userService.updateInfo(id, update);
        return ResponseEntity.ok(user);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/users/get")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        List<UserResponse> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }
}
package com.team4.LaboratoryManagement.controller;

import com.team4.LaboratoryManagement.dto.request.UpdateRequest;
import com.team4.LaboratoryManagement.model.User;
import com.team4.LaboratoryManagement.dto.request.UserRequest;
import com.team4.LaboratoryManagement.dto.response.UserResponse;
import com.team4.LaboratoryManagement.service.UserService;
import com.team4.LaboratoryManagement.service.UserServiceImpl;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class UserController {
    private final UserServiceImpl userServiceImpl;
    private final UserService userService;

    @PostMapping("/register")
    public UserResponse createUser (@Valid @RequestBody UserRequest userRequest){
        return userService.createUser(userRequest);
    }



    @GetMapping("/users/{id}")
    public UserResponse getUserInfo(@PathVariable Long id) {
        return userService.getUserById(id);
    }



    @DeleteMapping("/users/{id}")
    public String deleteUser(@PathVariable Long id) {
        userServiceImpl.softDeleteUser(id);
        return "User soft deleted successfully";
    }
    @PatchMapping("/users/{id}")
    public com.team4.LaboratoryManagement.model.User updateInfo(@PathVariable Long id, @RequestBody UpdateRequest update){
        return userServiceImpl.updateInfo(id, update);
    }
    @GetMapping("/users/get")
    public List<UserResponse> getAllUsers() {
        return userService.getAllUsers();
    }
}
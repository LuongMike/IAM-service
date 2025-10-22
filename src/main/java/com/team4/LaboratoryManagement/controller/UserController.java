package com.team4.LaboratoryManagement.controller;

import com.team4.LaboratoryManagement.dto.request.UserRequest;
import com.team4.LaboratoryManagement.dto.response.UserResponse;
import com.team4.LaboratoryManagement.service.UserServiceImpl;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class UserController {
    private final UserServiceImpl userServiceImpl;

    @PostMapping("/register")
    public UserResponse createUser (@Valid @RequestBody UserRequest userRequest){
        return userServiceImpl.createUser(userRequest);
    }
}
package com.example.LaboratoryManagement.controller;

import com.example.LaboratoryManagement.dto.request.UserRequest;
import com.example.LaboratoryManagement.dto.respone.UserResponse;
import com.example.LaboratoryManagement.model.User;
import com.example.LaboratoryManagement.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @PostMapping("/users")
    public UserResponse createUser (@Valid @RequestBody UserRequest userRequest){
        return userService.createUser(userRequest);
    }


        @GetMapping("/users/{id}")
        public User getUserInfo(@PathVariable Long id) {
            return userService.getUserById(id);
    }



    @DeleteMapping("/users/{id}")
    public String deleteUser(@PathVariable Long id) {
        userService.softDeleteUser(id);
        return "User soft deleted successfully";
    }
    @PutMapping("/users/{id}")
    public User updateInfo(@PathVariable Long id, @RequestBody User update){
        return userService.updateInfo(id, update);
    }
    @GetMapping("/users/get")
    public List<User> getAllUsers() {
        return userService.getAllActiveUsers();
    }

}

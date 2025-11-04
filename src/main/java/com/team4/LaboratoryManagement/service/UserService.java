package com.team4.LaboratoryManagement.service;

import com.team4.LaboratoryManagement.dto.request.UpdateRequest;
import com.team4.LaboratoryManagement.dto.request.UserRequest;
import com.team4.LaboratoryManagement.dto.response.UserResponse;
import com.team4.LaboratoryManagement.model.User;

import java.util.List;

public interface UserService {
    UserResponse createUser(UserRequest request);


    UserResponse getUserById(Long id);

    User updateInfo(Long id, UpdateRequest updatedUser);

    void softDeleteUser(Long userId);

    List<User> getActivatedUser();
    List<UserResponse> getAllUsers();

}

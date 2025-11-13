package com.example.LaboratoryManagement.service;

import com.example.LaboratoryManagement.dto.request.UserRequest;
import com.example.LaboratoryManagement.dto.respone.UserResponse;

public interface UserService {
    UserResponse createUser(UserRequest request);
}

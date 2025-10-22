package com.team4.LaboratoryManagement.service;

import com.team4.LaboratoryManagement.dto.request.UserRequest;
import com.team4.LaboratoryManagement.dto.response.UserResponse;

public interface UserService {
    UserResponse createUser(UserRequest request);

}

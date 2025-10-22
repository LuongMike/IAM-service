package com.team4.LaboratoryManagement.service;

import com.team4.LaboratoryManagement.dto.request.UserRequest;
import com.team4.LaboratoryManagement.dto.response.UserResponse;
import com.team4.LaboratoryManagement.model.User;
import com.team4.LaboratoryManagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService{

    private final UserRepository userRepository;
    private final AuditLogService auditLogService;

    @Override
    public UserResponse createUser(UserRequest request){
        if (userRepository.existsByEmail(request.getEmail())){
            throw new RuntimeException("Email already exists!");
        }

        if (userRepository.existsByPhoneNumber(request.getPhoneNumber())){
            throw new RuntimeException("Phone Number already exists!");
        }

        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new RuntimeException("Password and Confirm Password do not match!");
        }

        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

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
                .userIsActivated(true)
                .build();


        userRepository.save(user);
        auditLogService.logAction(user,"REGISTER", "Register new account:" + user.getEmail());

        return UserResponse.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .identifyNumber(user.getIdentifyNumber())
                .gender(user.getGender())
                .age(user.getAge())
                .address(user.getAddress())
                .dateOfBirth(user.getDateOfBirth())
                .userIsActivated(user.getUserIsActivated())
                .build();

    }

}
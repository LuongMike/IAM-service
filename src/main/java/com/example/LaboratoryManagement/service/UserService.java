package com.example.LaboratoryManagement.service;

import com.example.LaboratoryManagement.dto.request.UserRequest;
import com.example.LaboratoryManagement.dto.respone.UserResponse;
import com.example.LaboratoryManagement.model.User;
import com.example.LaboratoryManagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public UserResponse createUser(UserRequest request){
        if (userRepository.existsByEmail(request.getEmail())){
            throw new RuntimeException("Email already exists!");
        }

        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .address(request.getAddress())
                .date_of_birth(request.getDate_of_birth())
                .name(request.getName())
                .phone_number(request.getPhone_number())
                .gender(request.getGender())


                .build();

        userRepository.save(user);

        return UserResponse.builder()
                .email(user.getEmail())
                .build();

    }
    public List<UserResponse> getAllUsers() {
        List<UserResponse> responses = new ArrayList<>();
        for (User user : userRepository.findAll()) {
            responses.add(new UserResponse(user.getEmail()));
        }
        return responses;
    }
    public void softDeleteUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setUserIsActived(false);
        userRepository.save(user);
    }

}

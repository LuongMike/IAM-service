package com.example.LaboratoryManagement.service;

import com.example.LaboratoryManagement.dto.request.UserRequest;
import com.example.LaboratoryManagement.dto.respone.UserResponse;
import com.example.LaboratoryManagement.model.User;
import com.example.LaboratoryManagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public UserResponse createUser(UserRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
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

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    public User updateInfo(Long id, User updatedUser) {
        User u = userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (updatedUser.getGender() != null && !updatedUser.getGender().equals(u.getGender()))
            u.setGender(updatedUser.getGender());
        if (updatedUser.getName() != null && !updatedUser.getName().equals(u.getName()))
            u.setName(updatedUser.getName());
        if (updatedUser.getPhone_number() != null && !updatedUser.getPhone_number().equals(u.getPhone_number()))
            u.setPhone_number(updatedUser.getPhone_number());
        if (updatedUser.getDate_of_birth() != null && !updatedUser.getDate_of_birth().equals(u.getDate_of_birth()))
            u.setDate_of_birth(updatedUser.getDate_of_birth());
        if (updatedUser.getAddress() != null && !updatedUser.getAddress().equals(u.getAddress()))
            u.setAddress(updatedUser.getAddress());
        if (updatedUser.getEmail() != null && !updatedUser.getEmail().equals(u.getEmail()))
            u.setEmail(updatedUser.getEmail());
        return userRepository.save(u);


    }
    public void softDeleteUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setUserIsActived(false);
        userRepository.save(user);
    }
    public List<User> getAllActiveUsers() {
        return userRepository.findByUserIsActivedTrue();
    }
}

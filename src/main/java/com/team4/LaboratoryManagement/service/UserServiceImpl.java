package com.team4.LaboratoryManagement.service;

import com.team4.LaboratoryManagement.dto.request.UpdateRequest;
import com.team4.LaboratoryManagement.dto.request.UserRequest;
import com.team4.LaboratoryManagement.dto.response.UserResponse;
import com.team4.LaboratoryManagement.model.Role.Role;
import com.team4.LaboratoryManagement.model.User;
import com.team4.LaboratoryManagement.repository.Role.RoleRepository;
import com.team4.LaboratoryManagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService{

    private final UserRepository userRepository;
    private final AuditLogService auditLogService;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;




    @Override
    @Transactional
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

        Role role = roleRepository.findByRoleCode(request.getRoleName())
                .orElseThrow(() -> new RuntimeException("Role not found: " + request.getRoleName()));


        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .phoneNumber(request.getPhoneNumber())

                .gender(request.getGender())
                .age(request.getAge())
                .address(request.getAddress())
                .dateOfBirth(request.getDateOfBirth())
                .password(passwordEncoder.encode(request.getPassword()))
                .userIsActivated(true)
                .role(role)
                .build();


        userRepository.save(user);
        auditLogService.logAction(user,"REGISTER", "Register new account:" + user.getEmail());

        return UserResponse.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())

                .gender(user.getGender())
                .age(user.getAge())
                .address(user.getAddress())
                .dateOfBirth(user.getDateOfBirth())
                .userIsActivated(user.getUserIsActivated())
                .build();

    }

    @Override
    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        // Ép Hibernate load role (tránh LazyInitializationException)
        if (user.getRole() != null) {
            user.getRole().getRoleName();
        }

        UserResponse res = new UserResponse();
        res.setId(user.getId());
        res.setFullName(user.getFullName());
        res.setEmail(user.getEmail());
        res.setPhoneNumber(user.getPhoneNumber());
        res.setUserIsActivated(user.getUserIsActivated());
        res.setGender(user.getGender());
        res.setAddress(user.getAddress());
        res.setAge(user.getAge());
        res.setDateOfBirth(user.getDateOfBirth());
       // res.setIdentifyNumber(user.getIdentifyNumber());

        if (user.getRole() != null) {
            res.setRoleName(user.getRole().getRoleName());
        }
        return res;
    }

    @Override
    @Transactional
    public User updateInfo(Long id, UpdateRequest updatedUser) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (updatedUser.getGender() != null && !updatedUser.getGender().equals(user.getGender()))
            user.setGender(updatedUser.getGender());
        if (updatedUser.getFullName() != null && !updatedUser.getFullName().equals(user.getFullName()))
            user.setFullName(updatedUser.getFullName());
        if (updatedUser.getPhoneNumber() != null && !updatedUser.getPhoneNumber().equals(user.getPhoneNumber()))
            user.setPhoneNumber(updatedUser.getPhoneNumber());
        if (updatedUser.getDateOfBirth() != null && !updatedUser.getDateOfBirth().equals(user.getDateOfBirth()))
            user.setDateOfBirth(updatedUser.getDateOfBirth());
        if (updatedUser.getAddress() != null && !updatedUser.getAddress().equals(user.getAddress()))
            user.setAddress(updatedUser.getAddress());
        if (updatedUser.getEmail() != null && !updatedUser.getEmail().equals(user.getEmail()))
            user.setEmail(updatedUser.getEmail());

        return userRepository.save(user);
    }

    @Override
    @Transactional
    public void softDeleteUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setUserIsActivated(false);
        userRepository.save(user);
    }



    @Override
    public List<User> getActivatedUser() {
        return userRepository.findByUserIsActivatedTrue();
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {

        List<User> users = userRepository.findAll();
        List<UserResponse> responses = new ArrayList<>();

        for (User user : users) {
            UserResponse res = new UserResponse();
            res.setId(user.getId());
            res.setFullName(user.getFullName());
            res.setEmail(user.getEmail());
            res.setPhoneNumber(user.getPhoneNumber());
            res.setUserIsActivated(user.getUserIsActivated());
            res.setGender(user.getGender());
            res.setAddress(user.getAddress());
            res.setAge(user.getAge());
            res.setDateOfBirth(user.getDateOfBirth());
          //  res.setIdentifyNumber(user.getIdentifyNumber());

            // tránh lỗi null
            if (user.getRole() != null) {
                res.setRoleName(user.getRole().getRoleName());
            }

            responses.add(res);
        }

        return responses;
    }

}
package com.team4.LaboratoryManagement.utils.RoleUtils;

import com.team4.LaboratoryManagement.entity.User.User;
import com.team4.LaboratoryManagement.repository.Role.RoleRepository;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import com.team4.LaboratoryManagement.repository.User.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.NoSuchElementException;

@Component
@Data
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class checkPermissions {
    final UserRepository userRepository;

    public boolean checkPermissionUser(Long id, String... roleCode){
        User user = userRepository.findById(id).orElseThrow(() -> new NoSuchElementException("User not found"));

        if(!user.getUserIsActive()){
            return false;
        }

        String userRole = user.getRole().getRoleCode();

        for (String role : roleCode) {
            if (userRole.equalsIgnoreCase(role)) return true;
        }
        return false;
    }
}

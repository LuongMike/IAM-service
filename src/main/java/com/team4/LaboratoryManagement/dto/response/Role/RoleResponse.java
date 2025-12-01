package com.team4.LaboratoryManagement.dto.response.Role;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@AllArgsConstructor
@Data
@NoArgsConstructor
public class RoleResponse {
    private String roleName;
    private String roleCode;
    private String roleDescription;
    private Set<String> privileges;
    private boolean isActive;
}

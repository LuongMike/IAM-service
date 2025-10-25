package com.team4.LaboratoryManagement.dto.role.request.Role;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Set;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RoleRequest {
    private String roleName;
    private String roleCode;
    private String roleDescription;
    private List<String> privileges;
}

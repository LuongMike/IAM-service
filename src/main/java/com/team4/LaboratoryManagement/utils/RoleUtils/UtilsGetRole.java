package com.team4.LaboratoryManagement.utils.RoleUtils;

import com.team4.LaboratoryManagement.dto.role.response.Role.RoleResponse;
import com.team4.LaboratoryManagement.entity.Privileges.Privileges;
import com.team4.LaboratoryManagement.entity.Role.Role;

import java.util.List;
import java.util.stream.Collectors;

public class UtilsGetRole {
    public List<RoleResponse> getListRoleNoId(List<Role> roles) {
        return roles.stream()
                .map(role -> new RoleResponse(
                        role.getRoleName(),
                        role.getRoleCode(),
                        role.getRoleDescription(),
                        role.getPrivileges()
                                .stream()
                                .map(Privileges::getPrivilegeCode)
                                .collect(Collectors.toSet())
                ))
                .collect(Collectors.toList());
    }

    public RoleResponse getRoleNoId(Role role) {
        return new RoleResponse(
                role.getRoleName(),
                role.getRoleCode(),
                role.getRoleDescription(),
                role.getPrivileges()
                        .stream()
                        .map(Privileges::getPrivilegeCode)
                        .collect(Collectors.toSet())
        );
    }

}

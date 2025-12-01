package com.team4.LaboratoryManagement.utils.RoleUtils;

import com.team4.LaboratoryManagement.dto.response.Role.RoleResponse;
import com.team4.LaboratoryManagement.model.Privileges.Privileges;
import com.team4.LaboratoryManagement.model.Role.Role;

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
                                .collect(Collectors.toSet()),
                        role.isActive()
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
                        .collect(Collectors.toSet()),
                role.isActive()
        );
    }

}

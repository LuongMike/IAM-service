package com.team4.LaboratoryManagement.controller.role;

import com.team4.LaboratoryManagement.dto.request.Role.RoleRequest;
import com.team4.LaboratoryManagement.dto.response.Role.RoleResponse;
import com.team4.LaboratoryManagement.model.Role.Role;
import com.team4.LaboratoryManagement.service.Role.RoleService;
import com.team4.LaboratoryManagement.utils.RoleUtils.ApiResponse;
import com.team4.LaboratoryManagement.utils.RoleUtils.UtilsGetRole;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

/**
 * REST controller for role management operations.
 * Provides endpoints for CRUD operations on roles and their associated privileges.
 * All endpoints require ADMIN role.
 */
@Slf4j
@RestController
@RequestMapping("/role")
@RequiredArgsConstructor
@Tag(name = "Role Management", description = "Role management endpoints")
public class RoleController {
    private final RoleService roleService;
    private final UtilsGetRole utilGetRole = new UtilsGetRole();

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping({"/createRole"})
    @Operation(summary = "Create role", description = "Creates a new role with privileges")
    public ResponseEntity<String> createRole(@RequestBody RoleRequest roleRequest) {
        if (roleRequest.getPrivileges().isEmpty()){
            roleRequest.setPrivileges(Collections.singletonList("READ_ONLY_ACCESS"));
        }
        System.out.println("Role bắt đc nè: " + roleRequest);
        roleService.createRole(roleRequest);

        return ResponseEntity.status(HttpStatus.CREATED).body("Role created successfully");
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping({"/getAllRoles"})
    @Operation(summary = "Get all roles", description = "Retrieves all roles with their privileges")
    public ResponseEntity<ApiResponse<List<RoleResponse>>> getAllRoles() {
        List<Role> role = this.roleService.getAllRoles();
        List<RoleResponse> roleResponses = this.utilGetRole.getListRoleNoId(role);
        ApiResponse<List<RoleResponse>> response;
        if (roleResponses.isEmpty()) {
            response = new ApiResponse<>(HttpStatus.NO_CONTENT.value(), "No Data", roleResponses);
        } else {
            response = new ApiResponse<>(HttpStatus.OK.value(), "Success", roleResponses);
        }

        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping({"/getRole/{id}"})
    @Operation(summary = "Get role by ID", description = "Retrieves a role by its ID")
    public RoleResponse getRoleById(@PathVariable Long id) {
        return this.utilGetRole.getRoleNoId(this.roleService.getRoleById(id));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/updateRole/{Role_Code}")
    @Operation(summary = "Update role", description = "Updates an existing role")
    public ResponseEntity<String> updateRole(@PathVariable String Role_Code, @RequestBody RoleRequest role){
        System.out.println("role bắt đc nè: " + role);
        roleService.updateRole(Role_Code, role);
        return ResponseEntity.status(HttpStatus.OK).body("Update role successful");
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/deleteRole/{Role_Code}")
    @Operation(summary = "Delete role", description = "Deletes a role")
    public ResponseEntity<String> deleteRole(@PathVariable String Role_Code) {
        System.out.println("Role code nè: " + Role_Code);
        roleService.deleteRole(Role_Code);
        return ResponseEntity.status(HttpStatus.OK).body("Role deleted successful");
    }
}


package com.team4.LaboratoryManagement.controller.role;

import com.team4.LaboratoryManagement.dto.request.Role.RoleRequest;
import com.team4.LaboratoryManagement.dto.response.Role.RoleResponse;
import com.team4.LaboratoryManagement.model.Role.Role;
import com.team4.LaboratoryManagement.service.Role.RoleService;
import com.team4.LaboratoryManagement.utils.RoleUtils.ApiResponse;
import com.team4.LaboratoryManagement.utils.RoleUtils.UtilsGetRole;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/role")
@RequiredArgsConstructor
@Tag(name = "Role Management", description = "Role management endpoints")
public class RoleController {

    private final RoleService roleService;
    // Lưu ý: UtilsGetRole nên chuyển thành Bean hoặc Static method,
    // ở đây tạm thời giữ new instance để tránh sửa quá nhiều file khác
    private final UtilsGetRole utilGetRole = new UtilsGetRole();

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/createRole")
    @Operation(summary = "Create role", description = "Creates a new role with privileges")
    public ResponseEntity<ApiResponse<Void>> createRole(@RequestBody RoleRequest roleRequest) {
        log.info("Received request to create role: {}", roleRequest.getRoleName());

        // Fix: Check null before check empty
        if (roleRequest.getPrivileges() == null || roleRequest.getPrivileges().isEmpty()){
            roleRequest.setPrivileges(Collections.singletonList("READ_ONLY_ACCESS"));
        }

        roleService.createRole(roleRequest);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(HttpStatus.CREATED.value(), "Role created successfully"));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/getAllRoles")
    @Operation(summary = "Get all roles", description = "Retrieves all roles with their privileges")
    public ResponseEntity<ApiResponse<List<RoleResponse>>> getAllRoles() {
        List<Role> roles = roleService.getAllRoles();
        List<RoleResponse> roleResponses = utilGetRole.getListRoleNoId(roles);

        if (roleResponses.isEmpty()) {
            return ResponseEntity.ok(ApiResponse.success(HttpStatus.NO_CONTENT.value(), "No Data", roleResponses));
        }
        return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK.value(), "Success", roleResponses));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/getRole/{id}")
    @Operation(summary = "Get role by ID", description = "Retrieves a role by its ID")
    public ResponseEntity<ApiResponse<RoleResponse>> getRoleById(@PathVariable Long id) {
        Role role = roleService.getRoleById(id);
        RoleResponse response = utilGetRole.getRoleNoId(role);
        return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK.value(), "Success", response));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/updateRole/{roleCode}")
    @Operation(summary = "Update role", description = "Updates an existing role")
    public ResponseEntity<ApiResponse<Void>> updateRole(
            @PathVariable String roleCode,
            @RequestBody RoleRequest roleRequest) {

        log.info("Received request to update role: {}", roleCode);
        roleService.updateRole(roleCode, roleRequest);

        return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK.value(), "Update role successful"));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/deleteRole/{roleCode}")
    @Operation(summary = "Delete role", description = "Deletes a role")
    public ResponseEntity<ApiResponse<Void>> deleteRole(@PathVariable String roleCode) {
        log.info("Received request to delete role: {}", roleCode);
        roleService.deleteRole(roleCode);

        return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK.value(), "Role deleted successful"));
    }
}
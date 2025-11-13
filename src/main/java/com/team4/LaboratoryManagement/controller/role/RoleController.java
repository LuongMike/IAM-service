package com.team4.LaboratoryManagement.controller.role;

import com.team4.LaboratoryManagement.dto.request.Role.RoleRequest;
import com.team4.LaboratoryManagement.dto.response.Role.RoleResponse;
import com.team4.LaboratoryManagement.model.Role.Role;
import com.team4.LaboratoryManagement.service.Role.RoleService;
import com.team4.LaboratoryManagement.utils.RoleUtils.ApiResponse;
import com.team4.LaboratoryManagement.utils.RoleUtils.UtilsGetRole;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/role")
@AllArgsConstructor
public class RoleController {
    private final RoleService roleService;
    private final UtilsGetRole utilGetRole = new UtilsGetRole();

    @PreAuthorize("hasAnyRole('ADMIN')")
    @PostMapping({"/createRole"})
    public ResponseEntity<String> createRole(@RequestBody RoleRequest roleRequest) {
        if (roleRequest.getPrivileges().isEmpty()){
            roleRequest.setPrivileges(Collections.singletonList("READ_ONLY_ACCESS"));
        }
        System.out.println("Role bắt đc nè: " + roleRequest);
        roleService.createRole(roleRequest);

        return ResponseEntity.status(HttpStatus.CREATED).body("Role created successfully");
    }

    @PreAuthorize("hasAnyRole('ADMIN')")
    @GetMapping({"/getAllRoles"})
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

    @PreAuthorize("hasAnyRole('ADMIN')")
    @GetMapping({"/getRole/{id}"})
    public RoleResponse getRoleById(@PathVariable Long id) {
        return this.utilGetRole.getRoleNoId(this.roleService.getRoleById(id));
    }

    @PreAuthorize("hasAnyRole('ADMIN')")
    @PutMapping("/updateRole/{Role_Code}")
    public ResponseEntity<String> updateRole(@PathVariable String Role_Code, @RequestBody RoleRequest role){
        System.out.println("role bắt đc nè: " + role);
        roleService.updateRole(Role_Code, role);
        return ResponseEntity.status(HttpStatus.OK).body("Update role successful");
    }

    @PreAuthorize("hasAnyRole('ADMIN')")
    @DeleteMapping("/deleteRole/{Role_Code}")
    public ResponseEntity<String> deleteRole(@PathVariable String Role_Code) {
        System.out.println("Role code nè: " + Role_Code);
        roleService.deleteRole(Role_Code);
        return ResponseEntity.status(HttpStatus.OK).body("Role deleted successful");
    }
}


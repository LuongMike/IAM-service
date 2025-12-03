package com.team4.LaboratoryManagement.controller.privileges;

import com.team4.LaboratoryManagement.dto.request.Privilege.PrivilegeRequest;
import com.team4.LaboratoryManagement.model.Privileges.Privileges;
import com.team4.LaboratoryManagement.service.Privileges.PrivilegesService;
import com.team4.LaboratoryManagement.utils.RoleUtils.ApiResponse;
import com.team4.LaboratoryManagement.utils.RoleUtils.UtilsPrivileges.UtilsPrivileges;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for privilege management operations.
 * Provides endpoints for CRUD operations on privileges.
 * All endpoints require ADMIN role.
 */
@RestController
@RequestMapping("/api/privileges")
@RequiredArgsConstructor
@Tag(name = "Privilege Management", description = "Privilege management endpoints")
public class PrivilegesController {

    private final UtilsPrivileges utilsPrivileges;
    private final PrivilegesService privilegesService;

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/getAllPrivileges")
    @Operation(summary = "Get all privileges", description = "Retrieves all privileges")
    public ResponseEntity<ApiResponse<List<Privileges>>> getPrivileges() {
        List<Privileges> listPrivileges = utilsPrivileges.getAllPrivileges();
        ApiResponse<List<Privileges>> response;
        if (listPrivileges.isEmpty()) {
            response = new ApiResponse<>(204, "No Content", listPrivileges);
        } else {
            response = new ApiResponse<>(200, "Success", listPrivileges);
        }
        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/getPrivilege/{id}")
    @Operation(summary = "Get privilege by ID", description = "Retrieves a privilege by its ID")
    public ApiResponse<Privileges> getPrivilegeById(@PathVariable Long id) {
        Privileges privilege = utilsPrivileges.getPrivilegeById(id);
        if (privilege != null) {
            return new ApiResponse<>(200, "Success", privilege);
        } else {
            return new ApiResponse<>(404, "Privilege not found", null);
        }
    };

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/createPrivilege")
    @Operation(summary = "Create privilege", description = "Creates a new privilege")
    public ResponseEntity<String> createPrivilege(@RequestBody PrivilegeRequest body) {
        Privileges newPrivilege = privilegesService.CreatePrivilege(body);
        return ResponseEntity.status(201).body("Privilege created successfully");
    };

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/deletePrivilege/{id}")
    @Operation(summary = "Delete privilege", description = "Deletes a privilege")
    public ResponseEntity<String> deletePrivilege(@PathVariable Long id) {
        privilegesService.DeletePrivilege(id);
        return ResponseEntity.status(200).body("Privilege deleted successfully");
    };

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/updatePrivilege/{id}")
    @Operation(summary = "Update privilege", description = "Updates an existing privilege")
    public ResponseEntity<String> updatePrivilege(@PathVariable Long id, @RequestBody PrivilegeRequest body) {
        privilegesService.UpdatePrivilege(id, body);
        return ResponseEntity.status(200).body("Privilege updated successfully");
    };
}

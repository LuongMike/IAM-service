package com.team4.LaboratoryManagement.controller.privileges;

import com.team4.LaboratoryManagement.dto.role.request.Privilege.PrivilegeRequest;
import com.team4.LaboratoryManagement.entity.Privileges.Privileges;
import com.team4.LaboratoryManagement.service.Privileges.PrivilegesService;
import com.team4.LaboratoryManagement.utils.RoleUtils.ApiResponse;
import com.team4.LaboratoryManagement.utils.RoleUtils.UtilsPrivileges.UtilsPrivileges;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/privileges")
@AllArgsConstructor
public class PrivilegesController {

    private final UtilsPrivileges utilsPrivileges;
    private final PrivilegesService privilegesService;

    @GetMapping("/getAllPrivileges")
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

    @GetMapping("/getPrivilege/{id}")
    public ApiResponse<Privileges> getPrivilegeById(@PathVariable Long id) {
        Privileges privilege = utilsPrivileges.getPrivilegeById(id);
        if (privilege != null) {
            return new ApiResponse<>(200, "Success", privilege);
        } else {
            return new ApiResponse<>(404, "Privilege not found", null);
        }
    };

    @PostMapping("/createPrivilege")
    public ResponseEntity<String> createPrivilege(@RequestBody PrivilegeRequest body) {
        Privileges newPrivilege = privilegesService.CreatePrivilege(body);
        return ResponseEntity.status(201).body("Privilege created successfully");
    };

    @DeleteMapping("/deletePrivilege/{id}")
    public ResponseEntity<String> deletePrivilege(@PathVariable Long id) {
        privilegesService.DeletePrivilege(id);
        return ResponseEntity.status(200).body("Privilege deleted successfully");
    };

    @PatchMapping("/updatePrivilege/{id}")
    public ResponseEntity<String> updatePrivilege(@PathVariable Long id, @RequestBody PrivilegeRequest body) {
        privilegesService.UpdatePrivilege(id, body);
        return ResponseEntity.status(200).body("Privilege updated successfully");
    };
}

package com.team4.LaboratoryManagement.service.Role;

import com.team4.LaboratoryManagement.dto.request.Role.RoleRequest;
import com.team4.LaboratoryManagement.model.Privileges.Privileges;
import com.team4.LaboratoryManagement.model.Role.Role;
import com.team4.LaboratoryManagement.repository.Privileges.PrivilegesRepository;
import com.team4.LaboratoryManagement.repository.Role.RoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;

@Slf4j // Sử dụng Logger chuẩn
@Service
@RequiredArgsConstructor // Thay thế cho AllArgsConstructor để inject các field final
public class RoleService {

    private final RoleRepository roleRepository;
    private final PrivilegesRepository privilegesRepository;

    private Set<Privileges> getValidatedPrivileges(List<String> privilegeCode) {
        Set<Privileges> privileges = privilegesRepository.findByPrivilegeCodeIn(privilegeCode);
        if (privileges.size() != privilegeCode.size()) {
            log.error("Privilege validation failed. Requested: {}, Found: {}", privilegeCode.size(), privileges.size());
            throw new NoSuchElementException("One or more privileges not found");
        }
        return privileges;
    }

    @Transactional(readOnly = true)
    public List<Role> getAllRoles() {
        log.debug("Fetching all roles from database");
        return roleRepository.findAllRole();
    }

    @Transactional
    public void createRole(RoleRequest roleRequest) {
        log.info("Creating new role: {}", roleRequest.getRoleName());
        try {
            Role newRole = new Role();
            newRole.setRoleName(roleRequest.getRoleName());
            newRole.setRoleCode(roleRequest.getRoleCode());
            newRole.setRoleDescription(roleRequest.getRoleDescription());
            newRole.setActive(true);

            if (roleRequest.getPrivileges() != null && !roleRequest.getPrivileges().isEmpty()) {
                Set<Privileges> privileges = getValidatedPrivileges(roleRequest.getPrivileges());
                newRole.setPrivileges(privileges);
            }

            roleRepository.save(newRole);
            log.info("Role created successfully: {}", newRole.getRoleCode());
        } catch (DataIntegrityViolationException e) {
            log.error("Error creating role: Role code or name already exists");
            throw new DataIntegrityViolationException("Role name or code already exists", e);
        }
    }

    @Transactional(readOnly = true)
    public Role getRoleById(Long id) {
        return roleRepository.findRoleById(id)
                .orElseThrow(() -> new NoSuchElementException("Role not found with ID: " + id));
    }

    @Transactional
    public void updateRole(String roleCode, RoleRequest roleRequest) {
        log.info("Updating role with code: {}", roleCode);

        Role existingRole = roleRepository.findRoleByRoleCode(roleCode);
        if (existingRole == null) {
            throw new NoSuchElementException("Role not found with code: " + roleCode);
        }

        if (!existingRole.isActive()) {
            throw new IllegalArgumentException("Role is deactivated and cannot be updated.");
        }

        if (roleRequest.getRoleName() != null) {
            existingRole.setRoleName(roleRequest.getRoleName());
        }

        // Lưu ý: Thường ít khi cho update RoleCode vì nó liên kết nhiều nơi, nhưng nếu logic cho phép thì giữ lại
        if (roleRequest.getRoleCode() != null) {
            existingRole.setRoleCode(roleRequest.getRoleCode());
        }

        if (roleRequest.getRoleDescription() != null) {
            existingRole.setRoleDescription(roleRequest.getRoleDescription());
        }

        if (roleRequest.getPrivileges() != null) {
            if (roleRequest.getPrivileges().isEmpty()) {
                existingRole.getPrivileges().clear();
            } else {
                Set<Privileges> newPrivileges = getValidatedPrivileges(roleRequest.getPrivileges());
                existingRole.setPrivileges(newPrivileges);
            }
        }

        roleRepository.save(existingRole);
        log.info("Role updated successfully: {}", roleCode);
    }

    @Transactional
    public void deleteRole(String roleCode){
        log.info("Soft deleting role: {}", roleCode);
        Role existingRole = roleRepository.findRoleByRoleCode(roleCode);

        if (existingRole == null) {
            throw new NoSuchElementException("Role not found with code: " + roleCode);
        }

        existingRole.setActive(false);
        roleRepository.save(existingRole);
        log.info("Role soft deleted successfully");
    }
}
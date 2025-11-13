package com.team4.LaboratoryManagement.repository.Role;

import com.team4.LaboratoryManagement.model.Role.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {
    @Query(value = "SELECT r FROM Role r LEFT JOIN FETCH r.privileges WHERE r.roleId = :roleId")
    Optional<Role> findRoleById(@Param("roleId") Long id);

    @Query("SELECT DISTINCT r FROM Role r LEFT JOIN FETCH r.privileges")
    List<Role> findAllRole();

    @Query("SELECT r FROM Role r WHERE r.roleCode = :roleCode")
    Role findRoleByRoleCode(@Param("roleCode") String roleCode);

    Optional<Role> findByRoleName(String roleName);

    Optional<Role> findByRoleCode(String roleCode);
}

package com.team4.LaboratoryManagement.repository.Privileges;

import com.team4.LaboratoryManagement.entity.Privileges.Privileges;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Set;

public interface PrivilegesRepository extends JpaRepository<Privileges, Long>  {
    Set<Privileges> findByPrivilegeCodeIn(List<String> privilegeCode);
}

package com.team4.LaboratoryManagement.service.Privileges;


import com.team4.LaboratoryManagement.entity.Privileges.Privileges;
import com.team4.LaboratoryManagement.repository.Privileges.PrivilegesRepository;
import com.team4.LaboratoryManagement.dto.role.request.Privilege.PrivilegeRequest;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class PrivilegesService {
    private final PrivilegesRepository privilegesRepository;

    public PrivilegesService(PrivilegesRepository privilegesResponse) {
        this.privilegesRepository = privilegesResponse;
    }

   public List<Privileges> getAllPrivileges(){
       return this.privilegesRepository.findAll();
   }

   public Privileges getPrivilegeById(Long id){
       return (Privileges)this.privilegesRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Privilege not found"));
   }

   public Privileges CreatePrivilege(PrivilegeRequest privilegeRequest){
       Privileges privilege = new Privileges();
       privilege.setPrivilegeName(privilegeRequest.getPrivilegeName());
       privilege.setPrivilegeCode(privilegeRequest.getPrivilegeCode());
       return (Privileges) this.privilegesRepository.save(privilege);
   }

   public void DeletePrivilege(Long id){
       Privileges existingPrivilege = privilegesRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Privilege not found"));
       existingPrivilege.setIsActive(false);
       privilegesRepository.save(existingPrivilege);
   }

   public void UpdatePrivilege(Long id, PrivilegeRequest privilegeRequest){
       Privileges existingPrivilege = privilegesRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Privilege not found"));
       existingPrivilege.setPrivilegeName(privilegeRequest.getPrivilegeName());
       existingPrivilege.setPrivilegeCode(privilegeRequest.getPrivilegeCode());
       privilegesRepository.save(existingPrivilege);
   }
}

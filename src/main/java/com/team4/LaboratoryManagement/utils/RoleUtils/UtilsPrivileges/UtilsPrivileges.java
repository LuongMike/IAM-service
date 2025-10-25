package com.team4.LaboratoryManagement.utils.RoleUtils.UtilsPrivileges;

import com.team4.LaboratoryManagement.entity.Privileges.Privileges;
import com.team4.LaboratoryManagement.service.Privileges.PrivilegesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class UtilsPrivileges {
    private final PrivilegesService privilegesService;

    @Autowired
    public UtilsPrivileges(PrivilegesService privilegesService) {
        this.privilegesService = privilegesService;
    }

    public List<Privileges> getAllPrivileges(){
        return privilegesService.getAllPrivileges();
    }

    public Privileges getPrivilegeById(Long id){
        return privilegesService.getPrivilegeById(id);
    }

    public long findIdPrivilegeByName(String name){
        List<Privileges> listPrivileges = privilegesService.getAllPrivileges();
        for (Privileges privilege : listPrivileges) {
            if (privilege.getPrivilegeName().equals(name)) {
                return Math.toIntExact(privilege.getId());
            }
        }
        return -1;
    }

}

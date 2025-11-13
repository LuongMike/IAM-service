package com.team4.LaboratoryManagement.dto.request.Privilege;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PrivilegeRequest {
    private String privilegeCode;
    private String privilegeName;
}

package com.example.LaboratoryManagement.dto.respone;

import com.example.LaboratoryManagement.model.Gender;
import lombok.*;

import java.sql.Date;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserResponse {
    private String email;
    private String password;
    private Date date_of_birth;
    private String name;
    private String phone_number;
    private String address;
    private Gender gender;

}

package com.example.LaboratoryManagement.dto.request;

import com.example.LaboratoryManagement.model.Gender;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.sql.Date;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class UserRequest {
    private String email;
    private String password;
    private Date date_of_birth;
    private String name;
    private String phone_number;
    private String address;
    private Gender gender;
}

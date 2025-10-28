package com.team4.LaboratoryManagement.dto.request;

import com.team4.LaboratoryManagement.model.Gender;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UpdateRequest {
    private String fullName;
    private String email;
    private String phoneNumber;
    private Gender gender;
    private Integer age;
    private String address;
    private LocalDate dateOfBirth;


}

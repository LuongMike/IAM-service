package com.team4.LaboratoryManagement.dto.response;

import com.team4.LaboratoryManagement.model.Gender;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Builder
public class UserResponse {
    private long id;
    private String email;
    private String fullName;
    private String phoneNumber;
    private String identifyNumber;
    private Gender gender;
    private Integer age;
    private String address;
    private LocalDate dateOfBirth;
    private Boolean userIsActivated;

}

package com.example.LaboratoryManagement.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;

@Getter
public class LoginRequest {

    @NotBlank(message="Username must be not blank!")
    @Size(min = 4, max = 30, message = "Username must be from 4 to 30 characters!")
    private String username;

    @NotBlank(message = "Password must not be blank!")
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)[A-Za-z\\d]{8,12}$", message = "Password must be 8-12 " +
            "characters, including at least 1 uppercase letter, 1 lowercase letter and 1 number")
    private String password;
}

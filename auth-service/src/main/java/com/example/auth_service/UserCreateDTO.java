package com.example.auth_service;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.Email;
import lombok.Data;

@Data
public class UserCreateDTO {
    @Email @NotBlank
    private String email;

    @NotBlank
    private String firstName;

    @NotBlank
    private String lastName;

    @Size(min = 6)
    private String password;

    @NotBlank
    private String roleName;
}

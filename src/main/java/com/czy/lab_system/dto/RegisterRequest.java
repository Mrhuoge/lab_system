package com.czy.lab_system.dto;

import com.czy.lab_system.entity.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterRequest {

    @NotBlank(message = "Username must not be blank")
    @Size(max = 50, message = "Username must be at most 50 characters")
    private String username;

    @NotBlank(message = "Password must not be blank")
    @Size(max = 100, message = "Password must be at most 100 characters")
    private String password;

    @NotBlank(message = "Real name must not be blank")
    @Size(max = 100, message = "Real name must be at most 100 characters")
    private String realName;

    @Email(message = "Email format is invalid")
    @Size(max = 100, message = "Email must be at most 100 characters")
    private String email;

    @NotNull(message = "Role must not be null")
    private UserRole role;
}

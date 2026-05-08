package com.czy.lab_system.dto;

import com.czy.lab_system.entity.UserRole;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class LoginResponse {

    private Long id;
    private String username;
    private String realName;
    private UserRole role;
}

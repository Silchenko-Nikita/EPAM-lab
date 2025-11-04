package com.epam.module.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.ToString;

@Data
public class LoginRequest {

    @ToString.Exclude
    @NotBlank(message = "Username name is required")
    private String username;

    @ToString.Exclude
    @NotBlank(message = "Password is required")
    private String password;
}

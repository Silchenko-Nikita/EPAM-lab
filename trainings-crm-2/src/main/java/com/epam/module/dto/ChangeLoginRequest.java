package com.epam.module.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.ToString;
import jakarta.validation.constraints.Pattern;

@Data
public class ChangeLoginRequest {

    @ToString.Exclude
    @NotBlank(message = "Username name is required")
    private String username;

    @ToString.Exclude
    @NotBlank(message = "Old password is required")
    private String oldPassword;

    @ToString.Exclude
    @NotBlank(message = "New password is required")
    @Pattern(
            regexp = "^[A-Za-z0-9]{10}$",
            message = "New password must exactly 10 characters long, and be contained of A-Z, a-z, or digits"
    )
    private String newPassword;
}

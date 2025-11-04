package com.epam.module.dto;

import lombok.Data;
import lombok.ToString;
import jakarta.validation.constraints.NotBlank;

@Data
public class TrainerUpdateRequest {

    @ToString.Exclude
    @NotBlank(message = "Username is required")
    private String username;

    @ToString.Exclude
    @NotBlank(message = "First name is required")
    private String firstName;

    @ToString.Exclude
    @NotBlank(message = "Last name is required")
    private String lastName;

    private String specialization;

    private boolean active;
}

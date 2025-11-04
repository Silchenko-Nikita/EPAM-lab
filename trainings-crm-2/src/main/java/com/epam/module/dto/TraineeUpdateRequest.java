package com.epam.module.dto;

import lombok.Data;
import lombok.ToString;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;

@Data
public class TraineeUpdateRequest {

    @ToString.Exclude
    @NotBlank(message = "Username is required")
    private String username;

    @ToString.Exclude
    @NotBlank(message = "First name is required")
    private String firstName;

    @ToString.Exclude
    @NotBlank(message = "Last name is required")
    private String lastName;

    @ToString.Exclude
    private LocalDate dateOfBirth;

    @ToString.Exclude
    private String address;

    private boolean active;
}

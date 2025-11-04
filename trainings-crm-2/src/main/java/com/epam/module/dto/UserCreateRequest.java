package com.epam.module.dto;

import lombok.Data;
import lombok.ToString;
import jakarta.validation.constraints.NotBlank;

@Data
public class UserCreateRequest {

    @ToString.Exclude
    @NotBlank(message = "First name is required")
    private String firstName;

    @ToString.Exclude
    @NotBlank(message = "Last name is required")
    private String lastName;
}

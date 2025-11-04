package com.epam.module.dto;

import lombok.Data;
import lombok.ToString;
import jakarta.validation.constraints.NotBlank;

import java.util.Set;

@Data
public class UpdateTraineesTrainersListRequest {

    @ToString.Exclude
    @NotBlank(message = "Username name is required")
    private String username;

    private Set<String> trainersUsernames;
}

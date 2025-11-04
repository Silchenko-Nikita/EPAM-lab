package com.epam.module.dto;

import lombok.Data;
import lombok.ToString;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

@Data
public class TrainingCreateRequest {

    @ToString.Exclude
    @NotBlank(message = "Trainee username name is required")
    private String traineeUsername;

    @ToString.Exclude
    @NotBlank(message = "Trainer username name is required")
    private String trainerUsername;

    @NotBlank(message = "Name name is required")
    private String name;

    private String trainingType;

    private LocalDateTime startDate;

    private int duration;
}

package com.epam.controller.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import lombok.ToString;

import java.time.LocalDateTime;

@Data
public class TrainingActionRequest {
    public enum ActionType {
        ADD,
        DELETE
    }

    @ToString.Exclude
    @NotBlank(message = "Trainer username is required")
    private String trainerUsername;

    @ToString.Exclude
    @NotBlank(message = "Trainer first name is required")
    private String trainerFirstName;

    @ToString.Exclude
    @NotBlank(message = "Trainer last name is required")
    private String trainerLastName;

    private boolean trainerActive;

    @NotNull(message = "Start date is required")
    private LocalDateTime startDate;

    @Positive(message = "Duration should be greater then 0")
    private int duration;

    @NotNull(message = "Action type is required")
    private ActionType actionType;
}

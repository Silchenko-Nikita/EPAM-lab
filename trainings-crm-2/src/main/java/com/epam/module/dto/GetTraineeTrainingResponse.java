package com.epam.module.dto;

import lombok.Data;
import lombok.ToString;

import java.time.LocalDateTime;

@Data
public class GetTraineeTrainingResponse {

    private String name;

    private LocalDateTime startDate;

    private int duration;

    private String trainingType;

    @ToString.Exclude
    private String trainerUsername;
}

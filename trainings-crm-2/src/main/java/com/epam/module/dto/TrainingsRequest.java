package com.epam.module.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TrainingsRequest {
    private String username;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private String traineeOrTrainerUsername;
    private String trainingTypeName;
}

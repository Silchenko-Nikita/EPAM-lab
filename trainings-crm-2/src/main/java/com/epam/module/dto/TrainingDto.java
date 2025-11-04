package com.epam.module.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TrainingDto {
    private Long id;
    private Long traineeId;
    private Long trainerId;
    private String name;
    private Long trainingTypeId;
    private LocalDateTime startDate;
    private int duration;
}

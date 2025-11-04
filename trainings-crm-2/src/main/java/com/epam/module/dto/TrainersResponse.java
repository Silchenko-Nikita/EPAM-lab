package com.epam.module.dto;

import lombok.Data;

import java.util.Set;

@Data
public class TrainersResponse {
    private Set<GetTraineeTrainerResponse> trainers;
}

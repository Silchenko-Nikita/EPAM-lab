package com.epam.module.dto;

import lombok.Data;
import lombok.ToString;

import java.util.Set;

@Data
public class GetTrainerResponse {
    @ToString.Exclude
    private String firstName;

    @ToString.Exclude
    private String lastName;

    private String specialization;

    private boolean active;

    private Set<GetTrainerTraineeResponse> trainees;
}

package com.epam.module.dto;

import lombok.Data;
import lombok.ToString;

import java.time.LocalDate;
import java.util.Set;

@Data
public class TraineeUpdateResponse {

    @ToString.Exclude
    private String username;

    @ToString.Exclude
    private String firstName;

    @ToString.Exclude
    private String lastName;

    @ToString.Exclude
    private LocalDate dateOfBirth;

    @ToString.Exclude
    private String address;

    private boolean active;

    private Set<GetTraineeTrainerResponse> trainers;
}

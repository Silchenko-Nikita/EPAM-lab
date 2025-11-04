package com.epam.controller.dto;

import lombok.Data;
import lombok.ToString;

import java.util.Map;

@Data
public class TrainerTrainingsDurationSummary {
    @ToString.Exclude
    String trainerUsername;

    @ToString.Exclude
    private String trainerFirstName;

    @ToString.Exclude
    private String trainerLastName;

    private boolean trainerActive;

    private Map<String, Map<String, Integer>> durationsByYearsAndMonths;
}

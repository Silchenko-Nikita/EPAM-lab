package com.epam.service;

import com.epam.controller.dto.TrainerTrainingsDurationSummary;

/**
 * Service for aggregating a trainer’s training durations.
 */
public interface TrainerService {

    /**
     * Returns a summary of a trainer’s training durations grouped by year/month.
     *
     * @param trainerUsername unique trainer username
     * @return summary DTO with profile fields and map: {"YYYY": {"MM": minutes}}
     * @throws jakarta.persistence.EntityNotFoundException if the trainer does not exist
     */
    TrainerTrainingsDurationSummary getTrainingsDurationSummary(String trainerUsername);
}

package com.epam.service;

import com.epam.controller.dto.TrainerTrainingsDurationSummary;
import com.epam.controller.dto.TrainingActionRequest;

/**
 * Service that maintains a per-trainer monthly duration summary in MongoDB.
 */
public interface TrainerTrainingSummaryService {
    /**
     * Applies an ADD/DELETE training action to the trainer's summary.
     * ADD → atomically upsert and {@code $inc} the month bucket.
     * DELETE → atomically decrement the month bucket if it exists.
     *
     * @param event command with trainer identity, date/time, duration, and action type
     */
    void handleActionRequest(TrainingActionRequest event);

    /**
     * Loads the current summary for the given trainer.
     *
     * @param trainerUsername unique trainer username
     * @return DTO with profile fields and map {"YYYY": {"MM": minutes}}
     * @throws jakarta.persistence.EntityNotFoundException if the trainer summary does not exist
     */
    TrainerTrainingsDurationSummary getTrainingsDurationSummary(String trainerUsername);
}

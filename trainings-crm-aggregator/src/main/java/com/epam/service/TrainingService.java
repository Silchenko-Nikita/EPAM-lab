package com.epam.service;

import com.epam.controller.dto.TrainingActionRequest;

/**
 * Service for handling trainer trainings via ADD/DELETE actions.
 */
public interface TrainingService {
    enum HandleActionRequestResult {
        ADDED,
        CONFLICTED,
        DELETED,
        NOT_FOUND,
        NO_ACTION
    }

    /**
     * Processes a training action request (ADD or DELETE).
     * For ADD: if the trainer exists, rejects overlapping sessions;
     * otherwise saves the training. For DELETE: removes a training
     * by its {@code startDate} if found.
     *
     * @param trainingActionRequest input command containing trainer identity,
     *                              start date/time, duration, and action type
     * @return operation result (see {@link HandleActionRequestResult})
     */
    HandleActionRequestResult handleActionRequest(TrainingActionRequest trainingActionRequest);
}

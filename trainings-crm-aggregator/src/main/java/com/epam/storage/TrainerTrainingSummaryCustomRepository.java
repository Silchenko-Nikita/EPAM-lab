package com.epam.storage;

import com.epam.module.dto.Training;

public interface TrainerTrainingSummaryCustomRepository {
    void upsertAndIncrement(Training training);
    void decrementIfExists(Training training);
}

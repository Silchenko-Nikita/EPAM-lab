package com.epam.storage;

import com.epam.module.entity.TrainerTrainingSummary;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TrainerTrainingSummaryRepository extends MongoRepository<TrainerTrainingSummary, String>,
                                                            TrainerTrainingSummaryCustomRepository {
    Optional<TrainerTrainingSummary> findByTrainerUsername(String trainerUsername);
}

package com.epam.storage.impl;

import com.epam.module.dto.Training;
import com.epam.module.entity.TrainerTrainingSummary;
import com.epam.storage.TrainerTrainingSummaryCustomRepository;
import lombok.AllArgsConstructor;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

@Repository
@AllArgsConstructor
public class TrainerTrainingSummaryCustomRepositoryImpl implements TrainerTrainingSummaryCustomRepository {
    private final MongoTemplate mongoTemplate;

    @Override
    public void upsertAndIncrement(Training training) {
        Query query = new Query(Criteria.where("trainerUsername").is(training.getTrainerUsername()));
        String path = getDurationPath(training);

        Update update = new Update()
                .inc(path, training.getDuration())
                .setOnInsert("trainerUsername", training.getTrainerUsername())
                .setOnInsert("trainerFirstName", training.getTrainerFirstName())
                .setOnInsert("trainerLastName", training.getTrainerLastName())
                .setOnInsert("trainerActive", training.isTrainerActive());

        mongoTemplate.upsert(query, update, TrainerTrainingSummary.class);
    }

    @Override
    public void decrementIfExists(Training training) {
        String path  = getDurationPath(training);

        Query query = new Query(new Criteria().andOperator(
                Criteria.where("trainerUsername").is(training.getTrainerUsername()),
                Criteria.where(path).exists(true)
        ));

        int delta = -Math.abs(training.getDuration());

        Update update = new Update().inc(path, delta);

        mongoTemplate.updateFirst(query, update, TrainerTrainingSummary.class);
    }

    private String getDurationPath(Training training) {
        String year  = String.format("%04d", training.getStartDate().getYear());
        String month = String.format("%02d", training.getStartDate().getMonthValue());
        return String.format("durationsByYearsAndMonths.%s.%s", year, month);
    }
}

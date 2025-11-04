package com.epam.storage.impl;

import com.epam.module.dto.Training;
import com.epam.module.entity.TrainerTrainingSummary;
import org.bson.Document;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class TrainerTrainingSummaryCustomRepositoryImplTest {
    @Mock
    private MongoTemplate mongoTemplate;

    @InjectMocks
    private TrainerTrainingSummaryCustomRepositoryImpl repo;

    @Captor
    private ArgumentCaptor<Query> queryCaptor;

    @Captor
    private ArgumentCaptor<Update> updateCaptor;

    @Test
    void upsertAndIncrement_buildsExpectedQueryAndUpdate_withPaddedYearMonth() {
        var t = training(
                "David.Miller", "David", "Miller", true,
                LocalDateTime.of(2025, 7, 10, 10, 0), // July -> "07"
                90
        );
        String path = "durationsByYearsAndMonths.2025.07";

        repo.upsertAndIncrement(t);

        verify(mongoTemplate).upsert(queryCaptor.capture(), updateCaptor.capture(), eq(TrainerTrainingSummary.class));

        Document q = queryCaptor.getValue().getQueryObject();
        Document u = updateCaptor.getValue().getUpdateObject();

        assertThat(q).isEqualTo(new Document("trainerUsername", "David.Miller"));

        Document expectedInc = new Document(path, 90);
        Document expectedOnInsert = new Document("trainerUsername", "David.Miller")
                .append("trainerFirstName", "David")
                .append("trainerLastName", "Miller")
                .append("trainerActive", true);

        Document expected = new Document("$inc", expectedInc)
                .append("$setOnInsert", expectedOnInsert);

        assertThat(u).isEqualTo(expected);
    }

    @Test
    void decrementIfExists_buildsExpectedAndQuery_andIncWithNegativeDelta() {
        var t = training(
                "Alice.Smith", "Alice", "Smith", false,
                LocalDateTime.of(2024, 2, 1, 8, 30),
                45
        );
        String path = "durationsByYearsAndMonths.2024.02";

        repo.decrementIfExists(t);

        verify(mongoTemplate).updateFirst(queryCaptor.capture(), updateCaptor.capture(), eq(TrainerTrainingSummary.class));

        Document q = queryCaptor.getValue().getQueryObject();
        Document u = updateCaptor.getValue().getUpdateObject();

        Document expectedAnd0 = new Document("trainerUsername", "Alice.Smith");
        Document expectedAnd1 = new Document(path, new Document("$exists", true));
        Document expectedQuery = new Document("$and", java.util.List.of(expectedAnd0, expectedAnd1));
        assertThat(q).isEqualTo(expectedQuery);

        Document expectedInc = new Document(path, -45);
        Document expectedUpdate = new Document("$inc", expectedInc);
        assertThat(u).isEqualTo(expectedUpdate);
    }

    @Test
    void decrementIfExists_keepsNegativeWhenInputIsAlreadyNegative() {
        var t = training(
                "Bob.Jones", "Bob", "Jones", true,
                LocalDateTime.of(2023, 12, 31, 23, 0),
                -30
        );
        String path = "durationsByYearsAndMonths.2023.12";

        repo.decrementIfExists(t);

        verify(mongoTemplate).updateFirst(queryCaptor.capture(), updateCaptor.capture(), eq(TrainerTrainingSummary.class));

        Document u = updateCaptor.getValue().getUpdateObject();
        assertThat(u).isEqualTo(new Document("$inc", new Document(path, -30)));
    }

    private Training training(String username, String first, String last,
                                     boolean active, LocalDateTime start, int minutes) {
        Training t = new Training();
        t.setTrainerUsername(username);
        t.setTrainerFirstName(first);
        t.setTrainerLastName(last);
        t.setTrainerActive(active);
        t.setStartDate(start);
        t.setDuration(minutes);
        return t;
    }
}

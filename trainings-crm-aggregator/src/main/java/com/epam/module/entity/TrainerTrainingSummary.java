package com.epam.module.entity;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Map;

@Document(collection = "trainer_training_summaries")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TrainerTrainingSummary {
    @Id
    private String id;

    @NotBlank
    @Indexed(unique = true)
    private String trainerUsername;

    @NotBlank
    @Indexed
    private String trainerFirstName;

    @NotBlank
    @Indexed
    private String trainerLastName;

    private boolean trainerActive;

    private Map<String, Map<String, Integer>> durationsByYearsAndMonths;
}

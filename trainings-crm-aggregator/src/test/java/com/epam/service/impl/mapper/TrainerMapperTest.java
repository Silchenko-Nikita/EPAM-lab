package com.epam.service.impl.mapper;

import com.epam.controller.dto.TrainerTrainingsDurationSummary;
import com.epam.module.entity.Trainer;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.Map;
import java.util.TreeMap;

import static org.assertj.core.api.Assertions.assertThat;

class TrainerMapperTest {

    private final TrainerMapper mapper = Mappers.getMapper(TrainerMapper.class);

    @Test
    void toTrainingsDurationSummary_mapsAllFields_andCopiesMapContents() {
        Trainer trainer = new Trainer();
        trainer.setUsername("john.smith");
        trainer.setFirstName("John");
        trainer.setLastName("Smith");
        trainer.setActive(true);

        Map<String, Map<String, Integer>> durations = new TreeMap<>();
        durations.put("2025", new TreeMap<>(Map.of("01", 75, "02", 90)));

        TrainerTrainingsDurationSummary dto = mapper.toTrainingsDurationSummary(trainer, durations);

        assertThat(dto).isNotNull();
        assertThat(dto.getTrainerUsername()).isEqualTo("john.smith");
        assertThat(dto.getTrainerFirstName()).isEqualTo("John");
        assertThat(dto.getTrainerLastName()).isEqualTo("Smith");
        assertThat(dto.isTrainerActive()).isTrue();

        Map<String, Map<String, Integer>> actual = dto.getDurationsByYearsAndMonths();
        assertThat(actual).isEqualTo(durations);
        assertThat(actual).containsOnlyKeys("2025");
        assertThat(actual.get("2025"))
                .containsEntry("01", 75)
                .containsEntry("02", 90);
    }

    @Test
    void toTrainingsDurationSummary_emptyMap_ok() {
        Trainer trainer = new Trainer();
        trainer.setUsername("anna.lee");
        trainer.setFirstName("Anna");
        trainer.setLastName("Lee");
        trainer.setActive(false);

        Map<String, Map<String, Integer>> empty = new TreeMap<>();

        TrainerTrainingsDurationSummary dto = mapper.toTrainingsDurationSummary(trainer, empty);

        assertThat(dto).isNotNull();
        assertThat(dto.getTrainerUsername()).isEqualTo("anna.lee");
        assertThat(dto.getTrainerFirstName()).isEqualTo("Anna");
        assertThat(dto.getTrainerLastName()).isEqualTo("Lee");
        assertThat(dto.isTrainerActive()).isFalse();

        Map<String, Map<String, Integer>> actual = dto.getDurationsByYearsAndMonths();
        assertThat(actual).isEqualTo(empty);
        assertThat(actual).isEmpty();
    }

    @Test
    void toTrainingsDurationSummary_trainerNull_mapsOnlyDurations() {
        Map<String, Map<String, Integer>> durations = new TreeMap<>();
        durations.put("2024", new TreeMap<>(Map.of("12", 60)));

        TrainerTrainingsDurationSummary dto = mapper.toTrainingsDurationSummary(null, durations);

        assertThat(dto).isNotNull();
        assertThat(dto.getTrainerUsername()).isNull();
        assertThat(dto.getTrainerFirstName()).isNull();
        assertThat(dto.getTrainerLastName()).isNull();
        assertThat(dto.isTrainerActive()).isFalse();

        Map<String, Map<String, Integer>> actual = dto.getDurationsByYearsAndMonths();
        assertThat(actual).isEqualTo(durations);
        assertThat(actual).containsOnlyKeys("2024");
        assertThat(actual.get("2024")).containsEntry("12", 60);
    }

    @Test
    void toTrainingsDurationSummary_durationsNull_mapsOnlyTrainer() {
        Trainer trainer = new Trainer();
        trainer.setUsername("john.smith");
        trainer.setFirstName("John");
        trainer.setLastName("Smith");
        trainer.setActive(true);

        TrainerTrainingsDurationSummary dto = mapper.toTrainingsDurationSummary(trainer, null);

        assertThat(dto).isNotNull();
        assertThat(dto.getTrainerUsername()).isEqualTo("john.smith");
        assertThat(dto.getTrainerFirstName()).isEqualTo("John");
        assertThat(dto.getTrainerLastName()).isEqualTo("Smith");
        assertThat(dto.isTrainerActive()).isTrue();
        assertThat(dto.getDurationsByYearsAndMonths()).isNull();
    }

    @Test
    void toTrainingsDurationSummary_bothNull_returnsNull() {
        TrainerTrainingsDurationSummary dto = mapper.toTrainingsDurationSummary(null, null);

        assertThat(dto).isNull();
    }
}

package com.epam.service.impl.mapper;

import com.epam.controller.dto.TrainerTrainingsDurationSummary;
import com.epam.controller.dto.TrainingActionRequest;
import com.epam.module.dto.Training;
import com.epam.module.entity.TrainerTrainingSummary;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.LocalDateTime;
import java.util.*;

import static org.assertj.core.api.Assertions.*;

class TrainerTrainingSummaryMapperTest {

    private final TrainerTrainingSummaryMapper mapper = Mappers.getMapper(TrainerTrainingSummaryMapper.class);

    private static TrainingActionRequest sampleReq() {
        TrainingActionRequest r = new TrainingActionRequest();
        r.setTrainerUsername("David.Miller");
        r.setTrainerFirstName("David");
        r.setTrainerLastName("Miller");
        r.setTrainerActive(true);
        r.setStartDate(LocalDateTime.of(2025, 7, 10, 10, 0));
        r.setDuration(90);
        return r;
    }

    @Test
    void toTraining_mapsAllFields() {
        var req = sampleReq();

        Training t = mapper.toTraining(req);

        assertThat(t.getTrainerUsername()).isEqualTo("David.Miller");
        assertThat(t.getTrainerFirstName()).isEqualTo("David");
        assertThat(t.getTrainerLastName()).isEqualTo("Miller");
        assertThat(t.isTrainerActive()).isTrue();
        assertThat(t.getStartDate()).isEqualTo(LocalDateTime.of(2025, 7, 10, 10, 0));
        assertThat(t.getDuration()).isEqualTo(90);
    }

    @Test
    void toDto_sortsYearsAndMonths_andCopiesProfile() {
        Map<String, Integer> y2025 = new HashMap<>();
        y2025.put("10", 120);
        y2025.put("02", 60);

        Map<String, Map<String, Integer>> srcMap = new HashMap<>();
        srcMap.put("2025", y2025);
        srcMap.put("2024", Map.of("12", 30));
        srcMap.put("2026", null);

        TrainerTrainingSummary entity = TrainerTrainingSummary.builder()
                .trainerUsername("David.Miller")
                .trainerFirstName("David")
                .trainerLastName("Miller")
                .trainerActive(true)
                .durationsByYearsAndMonths(srcMap)
                .build();

        TrainerTrainingsDurationSummary dto = mapper.toDto(entity);

        assertThat(dto.getTrainerUsername()).isEqualTo("David.Miller");
        assertThat(dto.getTrainerFirstName()).isEqualTo("David");
        assertThat(dto.getTrainerLastName()).isEqualTo("Miller");
        assertThat(dto.isTrainerActive()).isTrue();

        var years = new ArrayList<>(dto.getDurationsByYearsAndMonths().keySet());
        assertThat(years).containsExactly("2024", "2025", "2026");
        assertThat(dto.getDurationsByYearsAndMonths()).isInstanceOf(TreeMap.class);

        Map<String, Integer> months2025 = dto.getDurationsByYearsAndMonths().get("2025");
        assertThat(months2025).isInstanceOf(TreeMap.class);
        assertThat(new ArrayList<>(months2025.keySet())).containsExactly("02", "10");
        assertThat(months2025.get("02")).isEqualTo(60);
        assertThat(months2025.get("10")).isEqualTo(120);

        Map<String, Integer> months2026 = dto.getDurationsByYearsAndMonths().get("2026");
        assertThat(months2026).isInstanceOf(TreeMap.class);
        assertThat(months2026).isEmpty();
    }

    @Test
    void sortedDurations_handlesNullAndEmpty() {
        Map<String, Map<String, Integer>> r1 = mapper.sortedDurations(null);
        assertThat(r1).isEmpty();
        assertThatThrownBy(() -> r1.put("x", Map.of()))
                .isInstanceOf(UnsupportedOperationException.class);

        Map<String, Map<String, Integer>> r2 = mapper.sortedDurations(Collections.emptyMap());
        assertThat(r2).isEmpty();
        assertThatThrownBy(() -> r2.put("x", Map.of()))
                .isInstanceOf(UnsupportedOperationException.class);
    }
}

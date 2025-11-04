package com.epam.service.impl.mapper;

import com.epam.controller.dto.TrainerTrainingsDurationSummary;
import com.epam.controller.dto.TrainingActionRequest;
import com.epam.module.dto.Training;
import com.epam.module.entity.TrainerTrainingSummary;
import org.mapstruct.*;

import java.util.Map;
import java.util.TreeMap;

@Mapper(componentModel = "spring")
public interface TrainerTrainingSummaryMapper {
    @Mapping(target = "trainerUsername", source = "trainerUsername")
    @Mapping(target = "trainerFirstName", source = "trainerFirstName")
    @Mapping(target = "trainerLastName", source = "trainerLastName")
    @Mapping(target = "trainerActive", source = "trainerActive")
    @Mapping(target = "startDate", source = "startDate")
    @Mapping(target = "duration", source = "duration")
    Training toTraining(TrainingActionRequest req);

    @Mapping(target = "durationsByYearsAndMonths", qualifiedByName = "sortedDurations")
    TrainerTrainingsDurationSummary toDto(TrainerTrainingSummary src);

    @Named("sortedDurations")
    default Map<String, Map<String, Integer>> sortedDurations(Map<String, Map<String, Integer>> source) {
        if (source == null || source.isEmpty()) return Map.of();
        Map<String, Map<String, Integer>> sorted = new TreeMap<>();
        for (var e : source.entrySet()) {
            Map<String, Integer> months = e.getValue();
            sorted.put(e.getKey(), months == null ? new TreeMap<>() : new TreeMap<>(months));
        }
        return sorted;
    }
}

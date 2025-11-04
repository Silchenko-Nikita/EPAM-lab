package com.epam.service.impl.mapper;

import com.epam.controller.dto.TrainerTrainingsDurationSummary;
import com.epam.module.entity.Trainer;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.Map;

@Mapper(componentModel = "spring")
public interface TrainerMapper {

    @Mapping(target = "trainerUsername", source = "trainer.username")
    @Mapping(target = "trainerFirstName", source = "trainer.firstName")
    @Mapping(target = "trainerLastName", source = "trainer.lastName")
    @Mapping(target = "trainerActive", source = "trainer.active")
    @Mapping(target = "durationsByYearsAndMonths", source = "durations")
    TrainerTrainingsDurationSummary toTrainingsDurationSummary(Trainer trainer,
                                                               Map<String, Map<String, Integer>> durations);
}

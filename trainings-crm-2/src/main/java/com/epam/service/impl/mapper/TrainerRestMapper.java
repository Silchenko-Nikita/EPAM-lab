package com.epam.service.impl.mapper;

import com.epam.module.dto.*;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TrainerRestMapper {
    GetTrainerResponse toGetTrainerResponse(TrainerDto trainerDto);
    TrainerUpdateResponse toTrainerUpdateResponse(TrainerDto trainerDto);
    GetTrainerTrainingResponse toGetTrainerTrainingResponse(TrainingDto trainingDto);

    @Mapping(target = "specialization", ignore = true)
    TrainerDto toTrainerDto(TrainerCreateRequest trainerCreateDto);
}

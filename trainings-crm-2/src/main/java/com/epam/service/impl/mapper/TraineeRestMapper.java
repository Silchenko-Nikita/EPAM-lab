package com.epam.service.impl.mapper;

import com.epam.module.dto.*;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TraineeRestMapper {
    GetTraineeResponse toGetTraineeResponse(TraineeDto traineeDto);
    TraineeUpdateResponse toTraineeUpdateResponse(TraineeDto traineeDto);
    GetTraineeTrainingResponse toGetTraineeTrainingResponse(TrainingDto trainingDto);
    TraineeDto toTraineeDto(TraineeCreateRequest traineeCreateDto);
}

package com.epam.service.impl.mapper;

import com.epam.module.dto.TrainingCreateRequest;
import com.epam.module.dto.TrainingDto;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TrainingRestMapper {
    TrainingDto toTraineeDto(TrainingCreateRequest trainingCreateRequest);
}

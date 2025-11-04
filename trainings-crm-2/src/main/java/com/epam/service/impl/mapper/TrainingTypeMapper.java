package com.epam.service.impl.mapper;

import com.epam.module.dto.TrainingTypeDto;
import com.epam.module.entity.TrainingType;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TrainingTypeMapper {
    TrainingTypeDto toDto(TrainingType trainingType);
    TrainingType toEntity(TrainingTypeDto dto);
}

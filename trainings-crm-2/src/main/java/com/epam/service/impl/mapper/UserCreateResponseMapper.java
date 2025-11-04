package com.epam.service.impl.mapper;

import com.epam.module.dto.TraineeDto;
import com.epam.module.dto.TrainerDto;
import com.epam.module.dto.UserCreateResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserCreateResponseMapper {
    UserCreateResponse toCreateResponse(TraineeDto traineeDto);
    UserCreateResponse toCreateResponse(TrainerDto trainerDto);
}

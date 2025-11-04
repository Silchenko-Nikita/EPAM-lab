package com.epam.service.impl.mapper;

import com.epam.module.dto.TrainerDto;
import com.epam.module.entity.Trainee;
import com.epam.module.entity.Trainer;
import com.epam.module.entity.TrainingType;
import com.epam.module.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface TrainerMapper {
    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "user.firstName", target = "firstName")
    @Mapping(source = "user.lastName", target = "lastName")
    @Mapping(source = "user.username", target = "username")
    @Mapping(source = "user.password", target = "password")
    @Mapping(source = "user.active", target = "active")
    @Mapping(source = "specialization.id", target = "specialization")
    @Mapping(source = "trainees", target = "traineeIds", qualifiedByName = "mapTraineeIds")
    TrainerDto toDto(Trainer trainer);

    @Mapping(target = "trainees", source = "traineeIds", qualifiedByName = "mapToTrainees")
    @Mapping(target = "user", source = ".", qualifiedByName = "mapToUser")
    @Mapping(target = "specialization", source = "specialization", qualifiedByName = "mapToTrainingType")
    Trainer toEntity(TrainerDto dto);

    @Named("mapTraineeIds")
    default Set<Long> mapTraineeIds(Set<Trainee> trainees) {
        if (trainees == null) { return null; }
        return trainees.stream()
                .map(Trainee::getId)
                .collect(Collectors.toSet());
    }

    @Named("mapToTrainees")
    default Set<Trainee> mapToTrainees(Set<Long> traineeIds) {
        if (traineeIds == null) { return null; }

        return traineeIds.stream().map(id -> {
            Trainee t = new Trainee();
            t.setId(id);
            return t;
        }).collect(Collectors.toSet());
    }

    @Named("mapToUser")
    default User mapToUser(TrainerDto dto) {
        if (dto == null) { return null; }

        User user = new User();
        user.setId(dto.getUserId());
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setUsername(dto.getUsername());
        user.setPassword(dto.getPassword());
        user.setActive(dto.isActive());
        return user;
    }

    @Named("mapToTrainingType")
    default TrainingType mapToTrainingType(Long id) {
        if (id == null) { return null; }
        TrainingType trainingType = new TrainingType();
        trainingType.setId(id);
        return trainingType;
    }
}

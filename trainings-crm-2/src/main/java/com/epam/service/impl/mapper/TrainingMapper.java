package com.epam.service.impl.mapper;

import com.epam.module.dto.TrainingActionRequest;
import com.epam.module.dto.TrainingDto;
import com.epam.module.entity.*;
import com.epam.service.messaging.command.TrainingActionCommand;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(componentModel = "spring")
public interface TrainingMapper {

    @Mapping(source = "trainee.id", target = "traineeId")
    @Mapping(source = "trainer.id", target = "trainerId")
    @Mapping(source = "trainingType.id", target = "trainingTypeId")
    TrainingDto toDto(Training training);

    @Mapping(source = "traineeId", target = "trainee", qualifiedByName = "mapTrainee")
    @Mapping(source = "trainerId", target = "trainer", qualifiedByName = "mapTrainer")
    @Mapping(source = "trainingTypeId", target = "trainingType", qualifiedByName = "mapTrainingType")
    Training toEntity(TrainingDto dto);

    @Mapping(source = "trainer.user.username", target = "trainerUsername")
    @Mapping(source = "trainer.user.firstName", target = "trainerFirstName")
    @Mapping(source = "trainer.user.lastName", target = "trainerLastName")
    @Mapping(source = "trainer.user.active", target = "trainerActive")
    @Mapping(source = "startDate", target = "startDate")
    @Mapping(source = "duration", target = "duration")
    TrainingActionCommand toCommandFromEntity(Training training);

    @Mapping(target = "actionType", constant = "ADD")
    TrainingActionCommand toCommand(TrainingActionRequest request);

    @Named("mapTrainee")
    default Trainee mapTrainee(Long id) {
        if (id == null) { return null; }

        Trainee trainee = new Trainee();
        User user = new User();
        trainee.setUser(user);
        trainee.setId(id);
        return trainee;
    }

    @Named("mapTrainer")
    default Trainer mapTrainer(Long id) {
        if (id == null) { return null; }

        Trainer trainer = new Trainer();
        User user = new User();
        trainer.setUser(user);
        trainer.setId(id);
        return trainer;
    }

    @Named("mapTrainingType")
    default TrainingType mapTrainingType(Long id) {
        if (id == null) { return null; }

        TrainingType type = new TrainingType();
        type.setId(id);
        return type;
    }
}

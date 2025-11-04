package com.epam.service.impl.mapper;

import com.epam.controller.dto.TrainingActionRequest;
import com.epam.module.entity.Trainer;
import com.epam.module.entity.Training;
import com.epam.service.TrainingService;
import com.epam.service.messaging.command.TrainingActionCommand;
import com.epam.service.messaging.command.TrainingActionResultEvent;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TrainingMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "trainer.id", ignore = true)
    @Mapping(target = "trainer.username", source = "trainerUsername")
    @Mapping(target = "trainer.firstName", source = "trainerFirstName")
    @Mapping(target = "trainer.lastName", source = "trainerLastName")
    @Mapping(target = "trainer.active", source = "trainerActive")
    @Mapping(target = "startDate", source = "startDate")
    @Mapping(target = "duration", source = "duration")
    Training toEntity(TrainingActionRequest req);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "trainer", source = "trainer")
    @Mapping(target = "startDate", source = "req.startDate")
    @Mapping(target = "duration", source = "req.duration")
    Training toEntity(TrainingActionRequest req, Trainer trainer);

    TrainingActionRequest toRequest(TrainingActionCommand source);
    TrainingActionCommand toCommand(TrainingActionRequest source);

    TrainingActionResultEvent.Result mapActionRequestResult(TrainingService.HandleActionRequestResult r);
}

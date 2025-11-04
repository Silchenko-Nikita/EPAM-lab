package com.epam.service.impl.mapper;

import com.epam.controller.dto.TrainingActionRequest;
import com.epam.module.entity.Trainer;
import com.epam.module.entity.Training;
import com.epam.service.TrainingService;
import com.epam.service.messaging.command.TrainingActionCommand;
import com.epam.service.messaging.command.TrainingActionResultEvent;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class TrainingMapperTest {

    private final TrainingMapper mapper = Mappers.getMapper(TrainingMapper.class);

    @Test
    void toEntity_fromRequest_createsTrainingAndNestedTrainer() {
        LocalDateTime start = LocalDateTime.of(2025, 1, 1, 9, 0);
        TrainingActionRequest req = new TrainingActionRequest();
        req.setTrainerUsername("john.smith");
        req.setTrainerFirstName("John");
        req.setTrainerLastName("Smith");
        req.setTrainerActive(true);
        req.setStartDate(start);
        req.setDuration(45);
        req.setActionType(TrainingActionRequest.ActionType.ADD);

        Training t = mapper.toEntity(req);

        assertThat(t).isNotNull();
        assertThat(t.getId()).isNull();

        assertThat(t.getStartDate()).isEqualTo(start);
        assertThat(t.getDuration()).isEqualTo(45);

        assertThat(t.getTrainer()).isNotNull();
        assertThat(t.getTrainer().getId()).isNull();
        assertThat(t.getTrainer().getUsername()).isEqualTo("john.smith");
        assertThat(t.getTrainer().getFirstName()).isEqualTo("John");
        assertThat(t.getTrainer().getLastName()).isEqualTo("Smith");
        assertThat(t.getTrainer().isActive()).isTrue();
    }

    @Test
    void toEntity_fromRequest_nullRequest_returnsNull() {
        Training t = mapper.toEntity(null);
        assertThat(t).isNull();
    }

    @Test
    void toEntity_withExistingTrainer_setsTrainerAndCoreFields() {
        LocalDateTime start = LocalDateTime.of(2025, 2, 2, 10, 0);
        TrainingActionRequest req = new TrainingActionRequest();
        req.setStartDate(start);
        req.setDuration(60);

        Trainer existing = new Trainer();
        existing.setId(7L);
        existing.setUsername("existing.user");
        existing.setFirstName("existing");
        existing.setLastName("user");
        existing.setActive(true);

        Training t = mapper.toEntity(req, existing);

        assertThat(t).isNotNull();
        assertThat(t.getId()).isNull();

        assertThat(t.getTrainer()).isSameAs(existing);

        assertThat(t.getStartDate()).isEqualTo(start);
        assertThat(t.getDuration()).isEqualTo(60);
    }

    @Test
    void toEntity_withExistingTrainer_nullRequest_mapsTrainerOnly() {
        Trainer existing = new Trainer();
        existing.setId(1L);

        Training t = mapper.toEntity(null, existing);

        assertThat(t).isNotNull();
        assertThat(t.getId()).isNull();
        assertThat(t.getTrainer()).isSameAs(existing);
        assertThat(t.getStartDate()).isNull();
        assertThat(t.getDuration()).isZero();
    }

    @Test
    void toEntity_withExistingTrainer_nullTrainer_setsNullTrainer() {
        LocalDateTime start = LocalDateTime.of(2025, 3, 3, 12, 0);
        TrainingActionRequest req = new TrainingActionRequest();
        req.setStartDate(start);
        req.setDuration(30);

        Training t = mapper.toEntity(req, null);

        assertThat(t).isNotNull();
        assertThat(t.getId()).isNull();
        assertThat(t.getTrainer()).isNull();
        assertThat(t.getStartDate()).isEqualTo(start);
        assertThat(t.getDuration()).isEqualTo(30);
    }
    @Test
    void toRequest_fromCommand_mapsAllFields() {
        var start = LocalDateTime.of(2025, 4, 4, 11, 30);

        var cmd = new TrainingActionCommand();
        cmd.setTrainerUsername("john.smith");
        cmd.setTrainerFirstName("John");
        cmd.setTrainerLastName("Smith");
        cmd.setTrainerActive(true);
        cmd.setStartDate(start);
        cmd.setDuration(75);
        cmd.setActionType(TrainingActionCommand.ActionType.ADD);

        TrainingActionRequest req = mapper.toRequest(cmd);

        assertThat(req).isNotNull();
        assertThat(req.getTrainerUsername()).isEqualTo("john.smith");
        assertThat(req.getTrainerFirstName()).isEqualTo("John");
        assertThat(req.getTrainerLastName()).isEqualTo("Smith");
        assertThat(req.isTrainerActive()).isTrue();
        assertThat(req.getStartDate()).isEqualTo(start);
        assertThat(req.getDuration()).isEqualTo(75);
        assertThat(req.getActionType()).isEqualTo(TrainingActionRequest.ActionType.ADD);
    }

    @Test
    void toRequest_null_returnsNull() {
        assertThat(mapper.toRequest(null)).isNull();
    }

    @Test
    void toCommand_fromRequest_mapsAllFields() {
        var start = LocalDateTime.of(2025, 5, 5, 9, 15);

        var req = new TrainingActionRequest();
        req.setTrainerUsername("alice.doe");
        req.setTrainerFirstName("Alice");
        req.setTrainerLastName("Doe");
        req.setTrainerActive(false);
        req.setStartDate(start);
        req.setDuration(30);
        req.setActionType(TrainingActionRequest.ActionType.DELETE);

        TrainingActionCommand cmd = mapper.toCommand(req);

        assertThat(cmd).isNotNull();
        assertThat(cmd.getTrainerUsername()).isEqualTo("alice.doe");
        assertThat(cmd.getTrainerFirstName()).isEqualTo("Alice");
        assertThat(cmd.getTrainerLastName()).isEqualTo("Doe");
        assertThat(cmd.isTrainerActive()).isFalse();
        assertThat(cmd.getStartDate()).isEqualTo(start);
        assertThat(cmd.getDuration()).isEqualTo(30);
        assertThat(cmd.getActionType()).isEqualTo(TrainingActionCommand.ActionType.DELETE);
    }

    @Test
    void toCommand_null_returnsNull() {
        assertThat(mapper.toCommand(null)).isNull();
    }

    @Test
    void mapActionRequestResult_mapsAllEnumValues() {
        assertThat(mapper.mapActionRequestResult(TrainingService.HandleActionRequestResult.ADDED))
                .isEqualTo(TrainingActionResultEvent.Result.ADDED);
        assertThat(mapper.mapActionRequestResult(TrainingService.HandleActionRequestResult.CONFLICTED))
                .isEqualTo(TrainingActionResultEvent.Result.CONFLICTED);
        assertThat(mapper.mapActionRequestResult(TrainingService.HandleActionRequestResult.DELETED))
                .isEqualTo(TrainingActionResultEvent.Result.DELETED);
        assertThat(mapper.mapActionRequestResult(TrainingService.HandleActionRequestResult.NOT_FOUND))
                .isEqualTo(TrainingActionResultEvent.Result.NOT_FOUND);
        assertThat(mapper.mapActionRequestResult(TrainingService.HandleActionRequestResult.NO_ACTION))
                .isEqualTo(TrainingActionResultEvent.Result.NO_ACTION);
    }

    @Test
    void mapActionRequestResult_null_returnsNull() {
        assertThat(mapper.mapActionRequestResult(null)).isNull();
    }

    @Test
    void toRequest_copiesActionType_ADD() {
        var start = LocalDateTime.of(2025, 6, 6, 8, 0);
        var cmd = new TrainingActionCommand();
        cmd.setTrainerUsername("user");
        cmd.setStartDate(start);
        cmd.setDuration(15);
        cmd.setActionType(TrainingActionCommand.ActionType.ADD);

        var req = mapper.toRequest(cmd);

        assertThat(req).isNotNull();
        assertThat(req.getActionType()).isEqualTo(TrainingActionRequest.ActionType.ADD);
        assertThat(req.getStartDate()).isEqualTo(start);
        assertThat(req.getDuration()).isEqualTo(15);
    }

    @Test
    void toRequest_copiesActionType_DELETE() {
        var cmd = new TrainingActionCommand();
        cmd.setActionType(TrainingActionCommand.ActionType.DELETE);

        var req = mapper.toRequest(cmd);

        assertThat(req).isNotNull();
        assertThat(req.getActionType()).isEqualTo(TrainingActionRequest.ActionType.DELETE);
    }

    @Test
    void toRequest_nullActionType_mapsToNull() {
        var cmd = new TrainingActionCommand();
        cmd.setActionType(null);

        var req = mapper.toRequest(cmd);

        assertThat(req).isNotNull();
        assertThat(req.getActionType()).isNull();
    }

    @Test
    void toCommand_copiesActionType_ADD() {
        var start = LocalDateTime.of(2025, 7, 7, 14, 0);
        var req = new TrainingActionRequest();
        req.setTrainerUsername("alice");
        req.setStartDate(start);
        req.setDuration(20);
        req.setActionType(TrainingActionRequest.ActionType.ADD);

        var cmd = mapper.toCommand(req);

        assertThat(cmd).isNotNull();
        assertThat(cmd.getActionType()).isEqualTo(TrainingActionCommand.ActionType.ADD);
        assertThat(cmd.getStartDate()).isEqualTo(start);
        assertThat(cmd.getDuration()).isEqualTo(20);
    }

    @Test
    void toCommand_copiesActionType_DELETE() {
        var req = new TrainingActionRequest();
        req.setActionType(TrainingActionRequest.ActionType.DELETE);

        var cmd = mapper.toCommand(req);

        assertThat(cmd).isNotNull();
        assertThat(cmd.getActionType()).isEqualTo(TrainingActionCommand.ActionType.DELETE);
    }

    @Test
    void toCommand_nullActionType_mapsToNull() {
        var req = new TrainingActionRequest();
        req.setActionType(null);

        var cmd = mapper.toCommand(req);

        assertThat(cmd).isNotNull();
        assertThat(cmd.getActionType()).isNull();
    }

    @Test
    void toEntity_partialTrainerFields_ok() {
        var start = LocalDateTime.of(2025, 8, 8, 9, 45);
        var req = new TrainingActionRequest();
        req.setTrainerUsername(null);
        req.setTrainerFirstName("OnlyFirst");
        req.setTrainerLastName(null);
        req.setTrainerActive(false);
        req.setStartDate(start);
        req.setDuration(10);

        var t = mapper.toEntity(req);

        assertThat(t).isNotNull();
        assertThat(t.getStartDate()).isEqualTo(start);
        assertThat(t.getDuration()).isEqualTo(10);
        assertThat(t.getTrainer()).isNotNull();
        assertThat(t.getTrainer().getUsername()).isNull();
        assertThat(t.getTrainer().getFirstName()).isEqualTo("OnlyFirst");
        assertThat(t.getTrainer().getLastName()).isNull();
        assertThat(t.getTrainer().isActive()).isFalse();
    }
}

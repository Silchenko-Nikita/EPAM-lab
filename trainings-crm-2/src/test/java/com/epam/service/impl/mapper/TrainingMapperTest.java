package com.epam.service.impl.mapper;

import com.epam.module.dto.TrainingActionRequest;
import com.epam.module.dto.TrainingDto;
import com.epam.module.entity.*;
import com.epam.service.messaging.command.TrainingActionCommand;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class TrainingMapperTest {

    private final TrainingMapper mapper = Mappers.getMapper(TrainingMapper.class);

    @Test
    void testToDto_success() {
        Training training = new Training();
        Trainee trainee = new Trainee();
        trainee.setId(1L);
        training.setTrainee(trainee);
        Trainer trainer = new Trainer();
        trainer.setId(1L);
        training.setTrainer(trainer);
        training.setName("Training 1");
        TrainingType trainingType = new TrainingType();
        trainingType.setId(1L);
        training.setTrainingType(trainingType);
        training.setStartDate(LocalDateTime.now());
        training.setDuration(60);

        TrainingDto dto = mapper.toDto(training);

        assertNotNull(dto);
        assertEquals(training.getName(), dto.getName());
        assertEquals(training.getTrainingType().getId(), dto.getTrainingTypeId());
        assertEquals(training.getStartDate(), dto.getStartDate());
        assertEquals(training.getDuration(), dto.getDuration());
        assertEquals(training.getTrainer().getId(), dto.getTrainerId());
        assertEquals(training.getTrainee().getId(), dto.getTraineeId());
    }

    @Test
    void testToDto_nullTrainer_success() {
        Training training = new Training();
        Trainee trainee = new Trainee();
        trainee.setId(1L);
        training.setTrainee(trainee);
        training.setName("Training 1");
        TrainingType trainingType = new TrainingType();
        trainingType.setId(1L);
        training.setTrainingType(trainingType);
        training.setStartDate(LocalDateTime.now());
        training.setDuration(60);

        TrainingDto dto = mapper.toDto(training);

        assertNotNull(dto);
        assertEquals(training.getName(), dto.getName());
        assertEquals(training.getTrainingType().getId(), dto.getTrainingTypeId());
        assertEquals(training.getStartDate(), dto.getStartDate());
        assertEquals(training.getDuration(), dto.getDuration());
        assertNull(dto.getTrainerId());
        assertEquals(training.getTrainee().getId(), dto.getTraineeId());
    }

    @Test
    void testToDto_nullTrainee_success() {
        Training training = new Training();
        Trainer trainer = new Trainer();
        trainer.setId(1L);
        training.setTrainer(trainer);
        training.setName("Training 1");
        TrainingType trainingType = new TrainingType();
        trainingType.setId(1L);
        training.setTrainingType(trainingType);
        training.setStartDate(LocalDateTime.now());
        training.setDuration(60);

        TrainingDto dto = mapper.toDto(training);

        assertNotNull(dto);
        assertEquals(training.getName(), dto.getName());
        assertEquals(training.getTrainingType().getId(), dto.getTrainingTypeId());
        assertEquals(training.getStartDate(), dto.getStartDate());
        assertEquals(training.getDuration(), dto.getDuration());
        assertEquals(training.getTrainer().getId(), dto.getTrainerId());
        assertNull(dto.getTraineeId());
    }

    @Test
    void testToDto_nullTrainingType_success() {
        Training training = new Training();
        Trainee trainee = new Trainee();
        trainee.setId(1L);
        training.setTrainee(trainee);
        Trainer trainer = new Trainer();
        trainer.setId(1L);
        training.setTrainer(trainer);
        training.setName("Training 1");
        training.setStartDate(LocalDateTime.now());
        training.setDuration(60);

        TrainingDto dto = mapper.toDto(training);

        assertNotNull(dto);
        assertEquals(training.getName(), dto.getName());
        assertNull(dto.getTrainingTypeId());
        assertEquals(training.getStartDate(), dto.getStartDate());
        assertEquals(training.getDuration(), dto.getDuration());
        assertEquals(training.getTrainer().getId(), dto.getTrainerId());
        assertEquals(training.getTrainee().getId(), dto.getTraineeId());
    }

    @Test
    void testToDto_nullTrainerId_success() {
        Training training = new Training();
        Trainee trainee = new Trainee();
        trainee.setId(1L);
        training.setTrainee(trainee);
        Trainer trainer = new Trainer();
        training.setTrainer(trainer);
        training.setName("Training 1");
        TrainingType trainingType = new TrainingType();
        trainingType.setId(1L);
        training.setTrainingType(trainingType);
        training.setStartDate(LocalDateTime.now());
        training.setDuration(60);

        TrainingDto dto = mapper.toDto(training);

        assertNotNull(dto);
        assertEquals(training.getName(), dto.getName());
        assertEquals(training.getTrainingType().getId(), dto.getTrainingTypeId());
        assertEquals(training.getStartDate(), dto.getStartDate());
        assertEquals(training.getDuration(), dto.getDuration());
        assertNull(dto.getTrainerId());
        assertEquals(training.getTrainee().getId(), dto.getTraineeId());
    }

    @Test
    void testToDto_nullTraineeId_success() {
        Training training = new Training();
        Trainee trainee = new Trainee();
        training.setTrainee(trainee);
        Trainer trainer = new Trainer();
        trainer.setId(1L);
        training.setTrainer(trainer);
        training.setName("Training 1");
        TrainingType trainingType = new TrainingType();
        trainingType.setId(1L);
        training.setTrainingType(trainingType);
        training.setStartDate(LocalDateTime.now());
        training.setDuration(60);

        TrainingDto dto = mapper.toDto(training);

        assertNotNull(dto);
        assertEquals(training.getName(), dto.getName());
        assertEquals(training.getTrainingType().getId(), dto.getTrainingTypeId());
        assertEquals(training.getStartDate(), dto.getStartDate());
        assertEquals(training.getDuration(), dto.getDuration());
        assertEquals(training.getTrainer().getId(), dto.getTrainerId());
        assertNull(dto.getTraineeId());
    }

    @Test
    void testToDto_nullTrainingTypeId_success() {
        Training training = new Training();
        Trainee trainee = new Trainee();
        trainee.setId(1L);
        training.setTrainee(trainee);
        Trainer trainer = new Trainer();
        trainer.setId(1L);
        training.setTrainer(trainer);
        training.setName("Training 1");
        TrainingType trainingType = new TrainingType();
        training.setTrainingType(trainingType);
        training.setStartDate(LocalDateTime.now());
        training.setDuration(60);

        TrainingDto dto = mapper.toDto(training);

        assertNotNull(dto);
        assertEquals(training.getName(), dto.getName());
        assertNull(dto.getTrainingTypeId());
        assertEquals(training.getStartDate(), dto.getStartDate());
        assertEquals(training.getDuration(), dto.getDuration());
        assertEquals(training.getTrainer().getId(), dto.getTrainerId());
        assertEquals(training.getTrainee().getId(), dto.getTraineeId());
    }

    @Test
    void testToEntity_success() {
        TrainingDto dto = new TrainingDto();
        dto.setTraineeId(1L);
        dto.setTrainerId(1L);
        dto.setName("TrainingDto 1");
        dto.setTrainingTypeId(1L);
        dto.setStartDate(LocalDateTime.now());
        dto.setDuration(90);

        Training training = mapper.toEntity(dto);

        assertNotNull(training);
        assertEquals(dto.getName(), training.getName());
        assertEquals(dto.getTrainingTypeId(), training.getTrainingType().getId());
        assertEquals(dto.getStartDate(), training.getStartDate());
        assertEquals(dto.getDuration(), training.getDuration());
        assertEquals(dto.getTrainerId(), training.getTrainer().getId());
        assertEquals(dto.getTraineeId(), training.getTrainee().getId());
    }

    @Test
    void testToCommandFromEntity_mapsTrainerNestedUser_andCoreFields() {
        var training = new Training();
        var trainer = new Trainer();
        var user = new User();
        user.setUsername("john.smith");
        user.setFirstName("John");
        user.setLastName("Smith");
        user.setActive(true);
        trainer.setUser(user);
        training.setTrainer(trainer);

        var start = LocalDateTime.of(2025, 9, 1, 10, 0);
        training.setStartDate(start);
        training.setDuration(90);

        TrainingActionCommand cmd = mapper.toCommandFromEntity(training);

        assertNotNull(cmd);
        assertEquals("john.smith", cmd.getTrainerUsername());
        assertEquals("John", cmd.getTrainerFirstName());
        assertEquals("Smith", cmd.getTrainerLastName());
        assertTrue(cmd.isTrainerActive());
        assertEquals(start, cmd.getStartDate());
        assertEquals(90, cmd.getDuration());
    }

    @Test
    void testToCommandFromEntity_nullInput_returnsNull() {
        assertNull(mapper.toCommandFromEntity(null));
    }

    @Test
    void testToCommand_setsActionTypeConstantAdd_evenIfRequestHasDelete() {
        var req = new TrainingActionRequest();
        req.setTrainerUsername("alice");
        req.setTrainerFirstName("Alice");
        req.setTrainerLastName("Doe");
        req.setTrainerActive(false);
        req.setStartDate(LocalDateTime.of(2025, 9, 2, 11, 0));
        req.setDuration(30);

        req.setActionType(TrainingActionRequest.ActionType.DELETE);

        TrainingActionCommand cmd = mapper.toCommand(req);

        assertNotNull(cmd);
        assertEquals("alice", cmd.getTrainerUsername());
        assertEquals("Alice", cmd.getTrainerFirstName());
        assertEquals("Doe", cmd.getTrainerLastName());
        assertFalse(cmd.isTrainerActive());
        assertEquals(req.getStartDate(), cmd.getStartDate());
        assertEquals(30, cmd.getDuration());
        assertEquals(TrainingActionCommand.ActionType.ADD, cmd.getActionType());
    }

    @Test
    void testToCommand_nullInput_returnsNull() {
        assertNull(mapper.toCommand(null));
    }

    @Test
    void testToEntity_createsNestedUserObjects_whenIdsPresent() {
        var dto = new TrainingDto();
        dto.setTraineeId(100L);
        dto.setTrainerId(200L);
        dto.setTrainingTypeId(300L);
        dto.setName("T");
        dto.setStartDate(LocalDateTime.of(2025, 9, 3, 12, 0));
        dto.setDuration(50);

        Training t = mapper.toEntity(dto);

        assertNotNull(t);
        assertNotNull(t.getTrainee());
        assertEquals(100L, t.getTrainee().getId());
        assertNotNull(t.getTrainee().getUser());

        assertNotNull(t.getTrainer());
        assertEquals(200L, t.getTrainer().getId());
        assertNotNull(t.getTrainer().getUser());

        assertNotNull(t.getTrainingType());
        assertEquals(300L, t.getTrainingType().getId());
    }

    @Test
    void testToEntity_allIdsNull_setsReferencesNull() {
        var dto = new TrainingDto();
        dto.setName("NoRefs");
        dto.setStartDate(LocalDateTime.of(2025, 9, 4, 9, 30));
        dto.setDuration(25);

        Training t = mapper.toEntity(dto);

        assertNotNull(t);
        assertNull(t.getTrainee());
        assertNull(t.getTrainer());
        assertNull(t.getTrainingType());
        assertEquals(dto.getStartDate(), t.getStartDate());
        assertEquals(25, t.getDuration());
    }

    @Test
    void toCommandFromEntity_whenTrainerIsNull_setsTrainerFieldsNull_andKeepsCoreFields() {
        var start = LocalDateTime.of(2025, 9, 1, 10, 0);
        var training = new Training();
        training.setTrainer(null);
        training.setStartDate(start);
        training.setDuration(45);

        TrainingActionCommand cmd = mapper.toCommandFromEntity(training);

        assertNotNull(cmd);
        assertNull(cmd.getTrainerUsername());
        assertNull(cmd.getTrainerFirstName());
        assertNull(cmd.getTrainerLastName());
        assertFalse(cmd.isTrainerActive());
        assertEquals(start, cmd.getStartDate());
        assertEquals(45, cmd.getDuration());
    }

    @Test
    void toCommandFromEntity_whenUserIsNull_setsTrainerFieldsNull_andActiveFalse() {
        var training = new Training();
        var trainer = new Trainer();
        trainer.setUser(null);
        training.setTrainer(trainer);
        training.setStartDate(LocalDateTime.of(2025, 9, 1, 11, 0));
        training.setDuration(30);

        TrainingActionCommand cmd = mapper.toCommandFromEntity(training);

        assertNotNull(cmd);
        assertNull(cmd.getTrainerUsername());
        assertNull(cmd.getTrainerFirstName());
        assertNull(cmd.getTrainerLastName());
        assertFalse(cmd.isTrainerActive());
    }

    @Test
    void toCommandFromEntity_whenUserFieldsNull_mapsEachNullSeparately() {
        var user = new User();
        user.setUsername(null);
        user.setFirstName(null);
        user.setLastName(null);
        user.setActive(true);

        var trainer = new Trainer();
        trainer.setUser(user);

        var training = new Training();
        training.setTrainer(trainer);
        training.setStartDate(LocalDateTime.of(2025, 9, 2, 9, 0));
        training.setDuration(20);

        TrainingActionCommand cmd = mapper.toCommandFromEntity(training);

        assertNotNull(cmd);
        assertNull(cmd.getTrainerUsername());
        assertNull(cmd.getTrainerFirstName());
        assertNull(cmd.getTrainerLastName());
        assertTrue(cmd.isTrainerActive());
    }

    @Test
    void toCommandFromEntity_whenUserActiveFalse_mapsFalse() {
        var user = new User();
        user.setActive(false);

        var trainer = new Trainer();
        trainer.setUser(user);

        var training = new Training();
        training.setTrainer(trainer);

        TrainingActionCommand cmd = mapper.toCommandFromEntity(training);

        assertNotNull(cmd);
        assertFalse(cmd.isTrainerActive());
    }

    @Test
    void toCommandFromEntity_whenTrainingNull_returnsNull() {
        assertNull(mapper.toCommandFromEntity(null));
    }

    @Test
    void testToDto_nullInput_returnsNull() {
        assertNull(mapper.toDto(null));
    }

    @Test
    void testToEntity_nullInput_returnsNull() {
        assertNull(mapper.toEntity(null));
    }

    @Test
    void testMapTrainee_withNull() {
        assertNull(mapper.mapTrainee(null));
    }

    @Test
    void testMapTrainer_withNull() {
        assertNull(mapper.mapTrainer(null));
    }

    @Test
    void testTrainingType_withNull() {
        assertNull(mapper.mapTrainingType(null));
    }
}

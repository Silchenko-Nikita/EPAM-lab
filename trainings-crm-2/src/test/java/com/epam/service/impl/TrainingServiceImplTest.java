package com.epam.service.impl;

import com.epam.module.dto.TrainingActionRequest;
import com.epam.module.dto.TrainingCreateRequest;
import com.epam.module.dto.TrainingDto;
import com.epam.module.entity.Trainee;
import com.epam.module.entity.Trainer;
import com.epam.module.entity.Training;
import com.epam.module.entity.User;
import com.epam.service.TrainingMapperHandlerService;
import com.epam.service.messaging.TrainingActionJmsClient;
import com.epam.service.messaging.command.TrainingActionCommand;
import com.epam.service.messaging.command.TrainingActionResultEvent;
import com.epam.service.messaging.exception.AggregatorUnavailableException;
import com.epam.service.messaging.exception.TrainingOverlapException;
import com.epam.service.impl.exception.DuplicateTrainingNameException;
import com.epam.service.impl.mapper.TrainingMapper;
import com.epam.storage.TrainerRepository;
import com.epam.storage.TrainingRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class TrainingServiceImplTest {
    @Mock
    private TrainingMapperHandlerService trainingMapperHandlerService;

    @Mock
    private TrainingRepository trainingRepository;

    @Mock
    private TrainerRepository trainerRepository;

    @Mock
    private TrainingMapper trainingMapper;

    @Mock
    private TrainingActionJmsClient trainingActionJmsClient;

    @InjectMocks
    private TrainingServiceImpl trainingService;

    @Test
    void create_success_okResult_returnsDto_and_sendsCommand() {
        TrainingDto dto = new TrainingDto();
        dto.setName("Name 1");
        dto.setStartDate(LocalDateTime.of(2025, 6, 30, 12, 0));
        dto.setDuration(60);

        Training entity = buildTrainingFromDto(dto);
        Trainee trainee = new Trainee(); trainee.setId(1L);
        Trainer trainer = buildTrainer(2L);
        entity.setTrainee(trainee);
        entity.setTrainer(trainer);

        Training saved = buildTrainingFromDto(dto);
        saved.setTrainee(trainee);
        saved.setTrainer(trainer);

        TrainingDto savedDto = new TrainingDto();
        savedDto.setName(dto.getName());
        savedDto.setStartDate(dto.getStartDate());
        savedDto.setDuration(dto.getDuration());

        TrainingActionRequest reqForCmd = new TrainingActionRequest();
        TrainingActionCommand cmd = new TrainingActionCommand();

        when(trainingMapper.toEntity(dto)).thenReturn(entity);
        when(trainingRepository.findCandidatesForOverlap(eq(1L), eq(2L), eq(dto.getStartDate().plusMinutes(60))))
                .thenReturn(Collections.emptyList());
        when(trainingRepository.save(entity)).thenReturn(saved);
        when(trainerRepository.findById(2L)).thenReturn(Optional.of(trainer));
        when(trainingMapper.toDto(saved)).thenReturn(savedDto);
        when(trainingMapper.toCommand(any(TrainingActionRequest.class))).thenReturn(cmd);
        when(trainingActionJmsClient.postTrainingAction(cmd)).thenReturn(event(TrainingActionResultEvent.Result.ADDED));

        TrainingDto result = trainingService.create(dto);

        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo(savedDto.getName());
        verify(trainingMapper).toCommand(any(TrainingActionRequest.class));
        verify(trainingActionJmsClient).postTrainingAction(cmd);
    }

    @Test
    void create_aggregator_conflicted_throwsTrainingOverlapException() {
        TrainingDto dto = new TrainingDto();
        dto.setName("N");
        dto.setStartDate(LocalDateTime.of(2025, 6, 30, 12, 0));
        dto.setDuration(60);

        Training entity = buildTrainingFromDto(dto);
        Trainee trainee = new Trainee(); trainee.setId(1L);
        Trainer trainer = buildTrainer(2L);
        entity.setTrainee(trainee);
        entity.setTrainer(trainer);

        Training saved = buildTrainingFromDto(dto);
        saved.setTrainee(trainee);
        saved.setTrainer(trainer);

        when(trainingMapper.toEntity(dto)).thenReturn(entity);
        when(trainingRepository.findCandidatesForOverlap(eq(1L), eq(2L), any()))
                .thenReturn(Collections.emptyList());
        when(trainingRepository.save(entity)).thenReturn(saved);
        when(trainerRepository.findById(2L)).thenReturn(Optional.of(trainer));
        when(trainingMapper.toCommand(any(TrainingActionRequest.class))).thenReturn(new TrainingActionCommand());
        when(trainingActionJmsClient.postTrainingAction(any())).thenReturn(event(TrainingActionResultEvent.Result.CONFLICTED));

        assertThatThrownBy(() -> trainingService.create(dto))
                .isInstanceOf(TrainingOverlapException.class);
    }

    @Test
    void create_aggregator_notFound_throwsEntityNotFoundException() {
        TrainingDto dto = new TrainingDto();
        dto.setName("N");
        dto.setStartDate(LocalDateTime.of(2025, 6, 30, 12, 0));
        dto.setDuration(60);

        Training entity = buildTrainingFromDto(dto);
        Trainee trainee = new Trainee(); trainee.setId(1L);
        Trainer trainer = buildTrainer(2L);
        entity.setTrainee(trainee);
        entity.setTrainer(trainer);

        Training saved = buildTrainingFromDto(dto);
        saved.setTrainee(trainee);
        saved.setTrainer(trainer);

        when(trainingMapper.toEntity(dto)).thenReturn(entity);
        when(trainingRepository.findCandidatesForOverlap(eq(1L), eq(2L), any()))
                .thenReturn(Collections.emptyList());
        when(trainingRepository.save(entity)).thenReturn(saved);
        when(trainerRepository.findById(2L)).thenReturn(Optional.of(trainer));
        when(trainingMapper.toCommand(any(TrainingActionRequest.class))).thenReturn(new TrainingActionCommand());
        when(trainingActionJmsClient.postTrainingAction(any()))
                .thenReturn(event(TrainingActionResultEvent.Result.NOT_FOUND));

        assertThatThrownBy(() -> trainingService.create(dto))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void create_aggregatorUnavailable_isPropagated_andNoRollback() {
        TrainingDto dto = new TrainingDto();
        dto.setName("N");
        dto.setStartDate(LocalDateTime.of(2025, 6, 30, 12, 0));
        dto.setDuration(60);

        Training entity = buildTrainingFromDto(dto);
        Trainee trainee = new Trainee(); trainee.setId(1L);
        Trainer trainer = buildTrainer(2L);
        entity.setTrainee(trainee);
        entity.setTrainer(trainer);

        Training saved = buildTrainingFromDto(dto);
        saved.setTrainee(trainee);
        saved.setTrainer(trainer);

        when(trainingMapper.toEntity(dto)).thenReturn(entity);
        when(trainingRepository.findCandidatesForOverlap(any(), any(), any()))
                .thenReturn(Collections.emptyList());
        when(trainingRepository.save(entity)).thenReturn(saved);
        when(trainerRepository.findById(2L)).thenReturn(Optional.of(trainer));
        when(trainingMapper.toCommand(any(TrainingActionRequest.class))).thenReturn(new TrainingActionCommand());
        when(trainingActionJmsClient.postTrainingAction(any()))
                .thenThrow(new AggregatorUnavailableException("down"));

        assertThatThrownBy(() -> trainingService.create(dto))
                .isInstanceOf(AggregatorUnavailableException.class);
        verify(trainingRepository).save(entity);
    }

    @Test
    void create_dataIntegrityViolation_mapsToDuplicateTrainingNameException() {
        TrainingDto dto = new TrainingDto();
        dto.setName("N");
        dto.setStartDate(LocalDateTime.of(2025, 6, 30, 12, 0));
        dto.setDuration(60);

        Training entity = buildTrainingFromDto(dto);
        when(trainingMapper.toEntity(dto)).thenReturn(entity);
        when(trainingRepository.findCandidatesForOverlap(any(), any(), any()))
                .thenReturn(Collections.emptyList());
        when(trainingRepository.save(entity)).thenThrow(new DataIntegrityViolationException("dup"));

        assertThatThrownBy(() -> trainingService.create(dto))
                .isInstanceOf(DuplicateTrainingNameException.class);
    }

    @Test
    void create_conflictPrecheck_returnsNull_andNotSaving() {
        TrainingDto dto = new TrainingDto();
        dto.setName("N");
        LocalDateTime start = LocalDateTime.of(2025, 6, 30, 12, 0);
        dto.setStartDate(start);
        dto.setDuration(60);

        Training entity = buildTrainingFromDto(dto);
        Trainee trainee = new Trainee(); trainee.setId(10L);
        Trainer trainer = buildTrainer(20L);
        entity.setTrainee(trainee);
        entity.setTrainer(trainer);

        Training existing = new Training();
        existing.setStartDate(start.minusMinutes(10));
        existing.setDuration(30);

        when(trainingMapper.toEntity(dto)).thenReturn(entity);
        when(trainingRepository.findCandidatesForOverlap(eq(10L), eq(20L), eq(start.plusMinutes(60))))
                .thenReturn(Collections.singletonList(existing));

        TrainingDto result = trainingService.create(dto);
        assertThat(result).isNull();
        verify(trainingRepository, never()).save(any());
    }

    @Test
    void find_found_returnsDto() {
        Training t = new Training();
        t.setName("Name 1");
        t.setStartDate(LocalDateTime.of(2025, 6, 30, 12, 0));
        TrainingDto dto = new TrainingDto();
        dto.setName("Name 1");
        dto.setStartDate(t.getStartDate());

        when(trainingRepository.findById(1L)).thenReturn(Optional.of(t));
        when(trainingMapper.toDto(t)).thenReturn(dto);

        TrainingDto result = trainingService.find(1L);
        assertThat(result.getName()).isEqualTo("Name 1");
    }

    @Test
    void find_notFound_throws() {
        when(trainingRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> trainingService.find(99L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void findAll_mapsEach() {
        Training t = new Training(); t.setName("N1");
        TrainingDto dto = new TrainingDto(); dto.setName("N1");

        Page<Training> page = new PageImpl<>(Collections.singletonList(t));
        when(trainingRepository.findAll(Pageable.unpaged())).thenReturn(page);
        when(trainingMapper.toDto(t)).thenReturn(dto);

        Page<TrainingDto> res = trainingService.findAll(Pageable.unpaged());
        assertThat(res.getContent()).hasSize(1);
        assertThat(res.getContent().get(0).getName()).isEqualTo("N1");
    }

    @Test
    void update_savesAndReturnsMapped() {
        TrainingDto dto = new TrainingDto(); dto.setName("U");
        Training entity = new Training(); entity.setName("U");
        Training updated = new Training(); updated.setName("U");
        TrainingDto out = new TrainingDto(); out.setName("U");

        when(trainingMapper.toEntity(dto)).thenReturn(entity);
        when(trainingRepository.save(entity)).thenReturn(updated);
        when(trainingMapper.toDto(updated)).thenReturn(out);

        TrainingDto result = trainingService.update(1L, dto);
        assertThat(result.getName()).isEqualTo("U");
    }

    @Test
    void delete_byId_success_okResult_callsLocalDelete_andSendsCommand() {
        Training entity = new Training();
        entity.setId(1L);
        entity.setDuration(60);
        Trainer trainer = buildTrainer(2L);
        entity.setTrainer(trainer);

        when(trainingRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(trainerRepository.findById(2L)).thenReturn(Optional.of(trainer));
        when(trainingMapper.toCommandFromEntity(entity)).thenReturn(new TrainingActionCommand());
        when(trainingActionJmsClient.postTrainingAction(any()))
                .thenReturn(event(TrainingActionResultEvent.Result.DELETED));

        trainingService.delete(1L);

        verify(trainingRepository).deleteById(1L);
        verify(trainingActionJmsClient).postTrainingAction(any());
    }

    @Test
    void delete_byId_notFound_throwsBeforeAnyAction() {
        when(trainingRepository.findById(1L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> trainingService.delete(1L))
                .isInstanceOf(EntityNotFoundException.class);
        verify(trainingRepository, never()).deleteById(anyLong());
    }

    @Test
    void delete_byName_success_okResult() {
        Training entity = new Training();
        entity.setId(1L);
        entity.setName("Name");
        entity.setDuration(60);
        Trainer trainer = buildTrainer(2L);
        entity.setTrainer(trainer);

        when(trainingRepository.findByName("Name")).thenReturn(Optional.of(entity));
        when(trainerRepository.findById(2L)).thenReturn(Optional.of(trainer));
        when(trainingMapper.toCommandFromEntity(entity)).thenReturn(new TrainingActionCommand());
        when(trainingActionJmsClient.postTrainingAction(any()))
                .thenReturn(event(TrainingActionResultEvent.Result.DELETED));

        trainingService.delete("Name");

        verify(trainingRepository).deleteById(1L);
    }

    @Test
    void delete_aggregatorUnavailable_isPropagated_butLocalDeleteAlreadyDone() {
        Training entity = new Training();
        entity.setId(1L);
        entity.setDuration(60);
        Trainer trainer = buildTrainer(2L);
        entity.setTrainer(trainer);

        when(trainingRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(trainerRepository.findById(2L)).thenReturn(Optional.of(trainer));
        when(trainingMapper.toCommandFromEntity(entity)).thenReturn(new TrainingActionCommand());
        when(trainingActionJmsClient.postTrainingAction(any()))
                .thenThrow(new AggregatorUnavailableException("down"));

        assertThatThrownBy(() -> trainingService.delete(1L))
                .isInstanceOf(AggregatorUnavailableException.class);

        verify(trainingRepository).deleteById(1L);
    }

    @Test
    void delete_aggregator_notFound_throwsEntityNotFound() {
        Training entity = new Training();
        entity.setId(1L);
        entity.setDuration(60);
        Trainer trainer = buildTrainer(2L);
        entity.setTrainer(trainer);

        when(trainingRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(trainerRepository.findById(2L)).thenReturn(Optional.of(trainer));
        when(trainingMapper.toCommandFromEntity(entity)).thenReturn(new TrainingActionCommand());
        when(trainingActionJmsClient.postTrainingAction(any()))
                .thenReturn(event(TrainingActionResultEvent.Result.NOT_FOUND));

        assertThatThrownBy(() -> trainingService.delete(1L))
                .isInstanceOf(EntityNotFoundException.class);

        verify(trainingRepository).deleteById(1L);
    }

    @Test
    void delete_aggregator_conflicted_throwsTrainingOverlapException() {
        Training entity = new Training();
        entity.setId(1L);
        entity.setDuration(60);
        Trainer trainer = buildTrainer(2L);
        entity.setTrainer(trainer);

        when(trainingRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(trainerRepository.findById(2L)).thenReturn(Optional.of(trainer));
        when(trainingMapper.toCommandFromEntity(entity)).thenReturn(new TrainingActionCommand());
        when(trainingActionJmsClient.postTrainingAction(any()))
                .thenReturn(event(TrainingActionResultEvent.Result.CONFLICTED));

        assertThatThrownBy(() -> trainingService.delete(1L))
                .isInstanceOf(TrainingOverlapException.class);

        verify(trainingRepository).deleteById(1L);
    }

    private Trainer buildTrainer(long id) {
        User u = new User();
        u.setId(id);
        u.setUsername("John.Doe");
        u.setFirstName("John");
        u.setLastName("Doe");
        u.setActive(true);

        Trainer t = new Trainer();
        t.setId(id);
        t.setUser(u);
        return t;
    }

    private Training buildTrainingFromDto(TrainingDto dto) {
        Training t = new Training();
        t.setName(dto.getName());
        t.setStartDate(dto.getStartDate());
        t.setDuration(dto.getDuration());
        return t;
    }

    private TrainingActionResultEvent event(TrainingActionResultEvent.Result r) {
        TrainingActionResultEvent e = new TrainingActionResultEvent();
        e.setResult(r);
        e.setCorrelationId("corr");
        return e;
    }
}

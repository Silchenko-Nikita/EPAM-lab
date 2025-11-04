package com.epam.service.impl;

import com.epam.controller.dto.TrainingActionRequest;
import com.epam.module.entity.Trainer;
import com.epam.module.entity.Training;
import com.epam.service.TrainingService;
import com.epam.service.impl.mapper.TrainingMapper;
import com.epam.storage.TrainerRepository;
import com.epam.storage.TrainingRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class TrainingServiceImplTest {

    @Mock
    TrainingRepository trainingRepository;

    @Mock
    TrainerRepository trainerRepository;

    @Mock
    TrainingMapper trainingMapper;

    @InjectMocks
    TrainingServiceImpl service;

    private final String trainerUsername = "John.Smith";
    private final String trainerFirst = "John";
    private final String trainerLast = "Smith";
    private final boolean trainerActive = true;
    private final LocalDateTime start = LocalDateTime.of(2025, 9, 1, 10, 0);
    private final int durationMin = 90;

    @Captor
    ArgumentCaptor<Training> trainingCaptor;

    TrainingActionRequest reqAddWithTrainer() {
        TrainingActionRequest req = mock(TrainingActionRequest.class);
        when(req.getActionType()).thenReturn(TrainingActionRequest.ActionType.ADD);
        when(req.getTrainerUsername()).thenReturn(trainerUsername);
        when(req.getTrainerFirstName()).thenReturn(trainerFirst);
        when(req.getTrainerLastName()).thenReturn(trainerLast);
        when(req.isTrainerActive()).thenReturn(trainerActive);
        when(req.getStartDate()).thenReturn(start);
        when(req.getDuration()).thenReturn(durationMin);
        return req;
    }

    TrainingActionRequest reqDelete() {
        TrainingActionRequest req = mock(TrainingActionRequest.class);
        when(req.getActionType()).thenReturn(TrainingActionRequest.ActionType.DELETE);
        when(req.getTrainerUsername()).thenReturn(trainerUsername);
        when(req.getStartDate()).thenReturn(start);
        return req;
    }

    TrainingActionRequest reqAddWithoutTrainerInDb() {
        return reqAddWithTrainer();
    }

    @Test
    void add_conflict_whenTrainerExists() {
        TrainingActionRequest req = reqAddWithTrainer();
        Trainer foundTrainer = new Trainer();
        foundTrainer.setId(42L);

        when(trainerRepository.findByUsername(trainerUsername))
                .thenReturn(Optional.of(foundTrainer));

        when(trainingRepository.existsOverlap(eq(42L), eq(start), eq(start.plusMinutes(durationMin))))
                .thenReturn(true);

        TrainingService.HandleActionRequestResult result = service.handleActionRequest(req);

        assertThat(result).isEqualTo(TrainingService.HandleActionRequestResult.CONFLICTED);
        verify(trainingRepository, never()).save(any());
        verify(trainingRepository).existsOverlap(42L, start, start.plusMinutes(durationMin));
    }

    @Test
    void add_ok_whenTrainerExists() {
        TrainingActionRequest req = reqAddWithTrainer();
        Trainer foundTrainer = new Trainer();
        foundTrainer.setId(7L);

        when(trainerRepository.findByUsername(trainerUsername))
                .thenReturn(Optional.of(foundTrainer));
        when(trainingRepository.existsOverlap(eq(7L), eq(start), eq(start.plusMinutes(durationMin))))
                .thenReturn(false);

        Training mapped = new Training();
        mapped.setTrainer(foundTrainer);
        mapped.setStartDate(start);
        mapped.setDuration(durationMin);
        when(trainingMapper.toEntity(req, foundTrainer)).thenReturn(mapped);

        TrainingService.HandleActionRequestResult result = service.handleActionRequest(req);

        assertThat(result).isEqualTo(TrainingService.HandleActionRequestResult.ADDED);
        verify(trainingRepository).save(trainingCaptor.capture());
        Training saved = trainingCaptor.getValue();
        assertThat(saved.getTrainer()).isSameAs(foundTrainer);
        assertThat(saved.getStartDate()).isEqualTo(start);
        assertThat(saved.getDuration()).isEqualTo(durationMin);
    }

    @Test
    void add_whenTrainerNotFound_createsTrainerFromDto() {
        TrainingActionRequest req = reqAddWithoutTrainerInDb();

        when(trainerRepository.findByUsername(trainerUsername))
                .thenReturn(Optional.empty());

        Trainer mappedTrainer = new Trainer();
        mappedTrainer.setUsername(trainerUsername);
        mappedTrainer.setFirstName(trainerFirst);
        mappedTrainer.setLastName(trainerLast);
        mappedTrainer.setActive(true);

        Training mapped = new Training();
        mapped.setTrainer(mappedTrainer);
        mapped.setStartDate(start);
        mapped.setDuration(durationMin);

        when(trainingMapper.toEntity(req)).thenReturn(mapped);

        TrainingService.HandleActionRequestResult result = service.handleActionRequest(req);

        assertThat(result).isEqualTo(TrainingService.HandleActionRequestResult.ADDED);
        verify(trainingRepository, never()).existsOverlap(anyLong(), any(), any());
        verify(trainingRepository).save(trainingCaptor.capture());

        Training saved = trainingCaptor.getValue();
        assertThat(saved.getStartDate()).isEqualTo(start);
        assertThat(saved.getDuration()).isEqualTo(durationMin);
        assertThat(saved.getTrainer()).isNotNull();
        assertThat(saved.getTrainer().getUsername()).isEqualTo(trainerUsername);
        assertThat(saved.getTrainer().getFirstName()).isEqualTo(trainerFirst);
        assertThat(saved.getTrainer().getLastName()).isEqualTo(trainerLast);
        assertThat(saved.getTrainer().isActive()).isTrue();
    }

    @Test
    void delete_ok_whenTrainerExists_andTrainingFound() {
        TrainingActionRequest req = reqDelete();
        Trainer foundTrainer = new Trainer();
        foundTrainer.setId(5L);

        when(trainerRepository.findByUsername(trainerUsername))
                .thenReturn(Optional.of(foundTrainer));

        Training training = new Training();
        training.setId(99L);
        when(trainingRepository.findByStartDate(start)).thenReturn(Optional.of(training));

        TrainingService.HandleActionRequestResult result = service.handleActionRequest(req);

        assertThat(result).isEqualTo(TrainingService.HandleActionRequestResult.DELETED);
        verify(trainingRepository).deleteById(99L);
    }

    @Test
    void delete_notFound_whenTrainerExists() {
        TrainingActionRequest req = reqDelete();
        Trainer foundTrainer = new Trainer();
        foundTrainer.setId(5L);

        when(trainerRepository.findByUsername(trainerUsername))
                .thenReturn(Optional.of(foundTrainer));
        when(trainingRepository.findByStartDate(start)).thenReturn(Optional.empty());

        TrainingService.HandleActionRequestResult result = service.handleActionRequest(req);

        assertThat(result).isEqualTo(TrainingService.HandleActionRequestResult.NOT_FOUND);
        verify(trainingRepository, never()).deleteById(anyLong());
    }

    @Test
    void delete_whenTrainerNotFound_returnsNotFound() {
        TrainingActionRequest req = reqDelete();

        when(trainerRepository.findByUsername(trainerUsername))
                .thenReturn(Optional.empty());

        TrainingService.HandleActionRequestResult result = service.handleActionRequest(req);

        assertThat(result).isEqualTo(TrainingService.HandleActionRequestResult.NOT_FOUND);
        verify(trainingRepository, never()).deleteById(anyLong());
    }

    @Test
    void noAction_unknownActionType() {
        TrainingActionRequest req = mock(TrainingActionRequest.class);
        when(req.getActionType()).thenReturn(null);

        TrainingService.HandleActionRequestResult result = service.handleActionRequest(req);

        assertThat(result).isEqualTo(TrainingService.HandleActionRequestResult.NO_ACTION);
        verifyNoInteractions(trainingRepository);
    }

    @Test
    void add_checksOverlapWithComputedEnd() {
        TrainingActionRequest req = reqAddWithTrainer();
        Trainer foundTrainer = new Trainer();
        foundTrainer.setId(13L);

        when(trainerRepository.findByUsername(trainerUsername))
                .thenReturn(Optional.of(foundTrainer));
        when(trainingRepository.existsOverlap(anyLong(), any(), any()))
                .thenReturn(false);

        service.handleActionRequest(req);

        verify(trainingRepository).existsOverlap(
                eq(13L),
                eq(start),
                eq(start.plusMinutes(durationMin))
        );
    }
}

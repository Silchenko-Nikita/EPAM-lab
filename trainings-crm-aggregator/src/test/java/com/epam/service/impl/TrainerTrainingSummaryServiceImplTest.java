package com.epam.service.impl;

import com.epam.controller.dto.TrainerTrainingsDurationSummary;
import com.epam.controller.dto.TrainingActionRequest;
import com.epam.module.dto.Training;
import com.epam.module.entity.TrainerTrainingSummary;
import com.epam.service.impl.mapper.TrainerTrainingSummaryMapper;
import com.epam.storage.TrainerTrainingSummaryRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TrainerTrainingSummaryServiceImplTest {
    @Mock
    TrainerTrainingSummaryRepository repository;

    @Mock
    TrainerTrainingSummaryMapper mapper;

    @InjectMocks
    TrainerTrainingSummaryServiceImpl service;

    @Test
    void handleActionRequest_ADD_callsUpsertAndIncrement() {
        var r = trainingActionRequest(TrainingActionRequest.ActionType.ADD);
        var t = trainingFromReq(r);
        when(mapper.toTraining(r)).thenReturn(t);

        service.handleActionRequest(r);

        verify(mapper, times(1)).toTraining(r);
        verify(repository, times(1)).upsertAndIncrement(t);
        verify(repository, never()).decrementIfExists(any());
    }

    @Test
    void handleActionRequest_DELETE_callsDecrementIfExists() {
        var r = trainingActionRequest(TrainingActionRequest.ActionType.DELETE);
        var t = trainingFromReq(r);
        when(mapper.toTraining(r)).thenReturn(t);

        service.handleActionRequest(r);

        verify(mapper, times(1)).toTraining(r);
        verify(repository, times(1)).decrementIfExists(t);
        verify(repository, never()).upsertAndIncrement(any());
    }

    @Test
    void getTrainingsDurationSummary_returnsDto() {
        String username = "David.Miller";
        var doc = new TrainerTrainingSummary();
        var dto = new TrainerTrainingsDurationSummary();

        when(repository.findByTrainerUsername(username)).thenReturn(Optional.of(doc));
        when(mapper.toDto(doc)).thenReturn(dto);

        var result = service.getTrainingsDurationSummary(username);

        assertThat(result).isSameAs(dto);
        verify(repository, times(1)).findByTrainerUsername(username);
        verify(mapper, times(1)).toDto(doc);
    }

    @Test
    void getTrainingsDurationSummary_throws_whenNotFound() {
        String username = "Unknown.User";
        when(repository.findByTrainerUsername(username)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getTrainingsDurationSummary(username))
                .isInstanceOf(EntityNotFoundException.class);

        verify(mapper, never()).toDto(any());
    }

    private TrainingActionRequest trainingActionRequest(TrainingActionRequest.ActionType type) {
        TrainingActionRequest r = new TrainingActionRequest();
        r.setTrainerUsername("David.Miller");
        r.setTrainerFirstName("David");
        r.setTrainerLastName("Miller");
        r.setTrainerActive(true);
        r.setStartDate(LocalDateTime.of(2025, 7, 10, 10, 0));
        r.setDuration(90);
        r.setActionType(type);
        return r;
    }

    private Training trainingFromReq(TrainingActionRequest r) {
        Training t = new Training();
        t.setTrainerUsername(r.getTrainerUsername());
        t.setTrainerFirstName(r.getTrainerFirstName());
        t.setTrainerLastName(r.getTrainerLastName());
        t.setTrainerActive(r.isTrainerActive());
        t.setStartDate(r.getStartDate());
        t.setDuration(r.getDuration());
        return t;
    }
}

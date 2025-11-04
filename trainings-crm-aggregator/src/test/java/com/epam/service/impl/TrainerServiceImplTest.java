package com.epam.service.impl;

import com.epam.controller.dto.TrainerTrainingsDurationSummary;
import com.epam.module.entity.Trainer;
import com.epam.module.entity.Training;
import com.epam.service.impl.mapper.TrainerMapper;
import com.epam.storage.TrainerRepository;
import com.epam.storage.TrainingRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TrainerServiceImplTest {

    @Mock
    TrainerRepository trainerRepository;

    @Mock
    TrainingRepository trainingRepository;

    @Mock
    TrainerMapper trainerMapper;

    @InjectMocks
    TrainerServiceImpl service;

    @Test
    void getTrainingsDurationSummary_ok_aggregatesAndSorts() {
        String username = "John.Smith";
        Trainer trainer = new Trainer();
        trainer.setUsername(username);
        trainer.setFirstName("John");
        trainer.setLastName("Smith");
        trainer.setActive(true);

        Training t1 = training(username, LocalDateTime.of(2024, 12, 31, 18, 0), 60);
        Training t2 = training(username, LocalDateTime.of(2025,  1,  1,  9, 0), 30);
        Training t3 = training(username, LocalDateTime.of(2025,  1, 15,  9, 0), 45);
        Training t4 = training(username, LocalDateTime.of(2025,  2, 10, 10, 0), 90);

        when(trainerRepository.findByUsername(username)).thenReturn(Optional.of(trainer));
        when(trainingRepository.findByTrainerUsernameOrderByStartDateAsc(username))
                .thenReturn(List.of(t1, t2, t3, t4));

        when(trainerMapper.toTrainingsDurationSummary(any(Trainer.class), any(Map.class)))
                .thenAnswer(inv -> {
                    Trainer tr = inv.getArgument(0, Trainer.class);
                    Map<String, Map<String, Integer>> durations = inv.getArgument(1);

                    TrainerTrainingsDurationSummary dto = new TrainerTrainingsDurationSummary();
                    dto.setTrainerUsername(tr.getUsername());
                    dto.setTrainerFirstName(tr.getFirstName());
                    dto.setTrainerLastName(tr.getLastName());
                    dto.setTrainerActive(tr.isActive());
                    dto.setDurationsByYearsAndMonths(durations);
                    return dto;
                });

        TrainerTrainingsDurationSummary dto = service.getTrainingsDurationSummary(username);

        assertThat(dto.getTrainerUsername()).isEqualTo(username);
        assertThat(dto.getTrainerFirstName()).isEqualTo("John");
        assertThat(dto.getTrainerLastName()).isEqualTo("Smith");
        assertThat(dto.isTrainerActive()).isTrue();

        Map<String, Map<String, Integer>> durations = dto.getDurationsByYearsAndMonths();

        assertThat(durations).isInstanceOf(TreeMap.class);
        assertThat(durations.keySet()).containsExactly("2024", "2025");

        assertThat(durations.get("2024")).isInstanceOf(TreeMap.class);
        assertThat(durations.get("2024").keySet()).containsExactly("12");
        assertThat(durations.get("2024").get("12")).isEqualTo(60);

        assertThat(durations.get("2025")).isInstanceOf(TreeMap.class);
        assertThat(durations.get("2025").keySet()).containsExactly("01", "02");
        assertThat(durations.get("2025").get("01")).isEqualTo(75);
        assertThat(durations.get("2025").get("02")).isEqualTo(90);

        verify(trainerRepository).findByUsername(username);
        verify(trainingRepository).findByTrainerUsernameOrderByStartDateAsc(username);
        verifyNoMoreInteractions(trainerRepository, trainingRepository);
    }

    @Test
    void getTrainingsDurationSummary_emptyTrainings_returnsEmptyDurations() {
        String username = "Anna.Lee";
        Trainer trainer = new Trainer();
        trainer.setUsername(username);
        trainer.setFirstName("Anna");
        trainer.setLastName("Lee");
        trainer.setActive(false);

        when(trainerRepository.findByUsername(username)).thenReturn(Optional.of(trainer));
        when(trainingRepository.findByTrainerUsernameOrderByStartDateAsc(username))
                .thenReturn(List.of());

        when(trainerMapper.toTrainingsDurationSummary(any(Trainer.class), any(Map.class)))
                .thenAnswer(inv -> {
                    Trainer tr = inv.getArgument(0, Trainer.class);
                    Map<String, Map<String, Integer>> durations = inv.getArgument(1);

                    TrainerTrainingsDurationSummary dto = new TrainerTrainingsDurationSummary();
                    dto.setTrainerUsername(tr.getUsername());
                    dto.setTrainerFirstName(tr.getFirstName());
                    dto.setTrainerLastName(tr.getLastName());
                    dto.setTrainerActive(tr.isActive());
                    dto.setDurationsByYearsAndMonths(durations);
                    return dto;
                });

        TrainerTrainingsDurationSummary dto = service.getTrainingsDurationSummary(username);

        assertThat(dto.getTrainerUsername()).isEqualTo(username);
        assertThat(dto.getTrainerFirstName()).isEqualTo("Anna");
        assertThat(dto.getTrainerLastName()).isEqualTo("Lee");
        assertThat(dto.isTrainerActive()).isFalse();

        assertThat(dto.getDurationsByYearsAndMonths()).isEmpty();

        verify(trainerRepository).findByUsername(username);
        verify(trainingRepository).findByTrainerUsernameOrderByStartDateAsc(username);
        verifyNoMoreInteractions(trainerRepository, trainingRepository);
    }

    @Test
    void getTrainingsDurationSummary_trainerNotFound_throws() {
        String missing = "John.Doe";
        when(trainerRepository.findByUsername(missing)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getTrainingsDurationSummary(missing))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining(missing);

        verify(trainerRepository).findByUsername(missing);
        verifyNoInteractions(trainingRepository);
    }

    private Training training(String trainerUsername, LocalDateTime start, int duration) {
        Trainer tr = new Trainer();
        tr.setUsername(trainerUsername);

        Training t = new Training();
        t.setTrainer(tr);
        t.setStartDate(start);
        t.setDuration(duration);
        return t;
    }
}

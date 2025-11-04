package com.epam.service.impl;

import com.epam.module.dto.TrainingCreateRequest;
import com.epam.module.dto.TrainingDto;
import com.epam.module.entity.Trainee;
import com.epam.module.entity.Trainer;
import com.epam.module.entity.TrainingType;
import com.epam.service.impl.mapper.TrainingRestMapper;
import com.epam.storage.TraineeRepository;
import com.epam.storage.TrainerRepository;
import com.epam.storage.TrainingTypeRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class TrainingMapperHandlerServiceImplTest {

    @Mock
    private TraineeRepository traineeRepository;

    @Mock
    private TrainerRepository trainerRepository;

    @Mock
    private TrainingTypeRepository trainingTypeRepository;

    @Mock
    private TrainingRestMapper trainingRestMapper;

    @InjectMocks
    private TrainingMapperHandlerServiceImpl trainingMapperHandlerService;

    @Test
    void getTraining_shouldReturnDtoCorrectly() {
        TrainingCreateRequest request = new TrainingCreateRequest();
        request.setTraineeUsername("traineeUser");
        request.setTrainerUsername("trainerUser");
        request.setTrainingType("Cardio");
        request.setName("Morning Session");
        request.setStartDate(LocalDateTime.of(2025, 1, 1, 9, 0));
        request.setDuration(60);

        TrainingDto mappedDto = new TrainingDto();
        mappedDto.setName("Morning Session");
        mappedDto.setStartDate(request.getStartDate());
        mappedDto.setDuration(60);

        Trainee trainee = new Trainee();
        trainee.setId(1L);
        Trainer trainer = new Trainer();
        trainer.setId(2L);
        TrainingType type = new TrainingType();
        type.setId(3L);

        Mockito.when(trainingRestMapper.toTraineeDto(request)).thenReturn(mappedDto);
        Mockito.when(traineeRepository.findByUserUsername("traineeUser")).thenReturn(Optional.of(trainee));
        Mockito.when(trainerRepository.findByUserUsername("trainerUser")).thenReturn(Optional.of(trainer));
        Mockito.when(trainingTypeRepository.findByName("Cardio")).thenReturn(Optional.of(type));

        TrainingDto result = trainingMapperHandlerService.getTraining(request);

        assertEquals("Morning Session", result.getName());
        assertEquals(1L, result.getTraineeId());
        assertEquals(2L, result.getTrainerId());
        assertEquals(3L, result.getTrainingTypeId());
        assertEquals(request.getStartDate(), result.getStartDate());
        assertEquals(60, result.getDuration());
    }

    @Test
    void getTraining_shouldThrow_whenTraineeNotFound() {
        TrainingCreateRequest request = new TrainingCreateRequest();
        request.setTraineeUsername("not_found");

        Mockito.when(traineeRepository.findByUserUsername("not_found")).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> trainingMapperHandlerService.getTraining(request));
    }

    @Test
    void getTraining_shouldThrow_whenTrainerNotFound() {
        TrainingCreateRequest request = new TrainingCreateRequest();
        request.setTraineeUsername("traineeUser");
        request.setTrainerUsername("not_found");

        Mockito.when(traineeRepository.findByUserUsername("traineeUser")).thenReturn(Optional.of(new Trainee()));

        assertThrows(EntityNotFoundException.class, () -> trainingMapperHandlerService.getTraining(request));
    }

    @Test
    void getTraining_shouldThrow_whenTrainingTypeNotFound() {
        TrainingCreateRequest request = new TrainingCreateRequest();
        request.setTraineeUsername("traineeUser");
        request.setTrainerUsername("trainerUser");
        request.setTrainingType("missing");

        Mockito.when(traineeRepository.findByUserUsername("traineeUser")).thenReturn(Optional.of(new Trainee()));

        assertThrows(EntityNotFoundException.class, () -> trainingMapperHandlerService.getTraining(request));
    }
}

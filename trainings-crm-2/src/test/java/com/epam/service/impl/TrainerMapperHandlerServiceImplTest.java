package com.epam.service.impl;

import com.epam.module.dto.*;
import com.epam.module.entity.Trainee;
import com.epam.module.entity.TrainingType;
import com.epam.module.entity.User;
import com.epam.service.impl.mapper.TrainerRestMapper;
import com.epam.storage.TraineeRepository;
import com.epam.storage.TrainingTypeRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.Set;

@ExtendWith(MockitoExtension.class)
class TrainerMapperHandlerServiceImplTest {

    @Mock
    private TraineeRepository traineeRepository;

    @Mock
    private TrainingTypeRepository trainingTypeRepository;

    @Mock
    private TrainerRestMapper trainerRestMapper;

    @InjectMocks
    private TrainerMapperHandlerServiceImpl service;

    @Test
    void getGetTrainerResponse_shouldReturnMappedResponse() {
        TrainerDto trainerDto = new TrainerDto();
        trainerDto.setTraineeIds(Set.of(1L));
        trainerDto.setSpecialization(101L);

        Trainee trainee = new Trainee();
        User user = new User();
        user.setUsername("Alice.Smith");
        user.setFirstName("Alice");
        user.setLastName("Smith");
        trainee.setUser(user);

        TrainingType type = new TrainingType();
        type.setId(101L);
        type.setName("Strength");

        GetTrainerResponse mapped = new GetTrainerResponse();
        mapped.setActive(true);

        Mockito.when(trainerRestMapper.toGetTrainerResponse(trainerDto)).thenReturn(mapped);
        Mockito.when(traineeRepository.findById(1L)).thenReturn(Optional.of(trainee));
        Mockito.when(trainingTypeRepository.findById(101L)).thenReturn(Optional.of(type));

        GetTrainerResponse response = service.getGetTrainerResponse(trainerDto);

        Assertions.assertEquals("Strength", response.getSpecialization());
        Assertions.assertEquals(1, response.getTrainees().size());
    }

    @Test
    void getTrainerUpdateResponse_shouldReturnMappedUpdateResponse() {
        TrainerDto trainerDto = new TrainerDto();
        trainerDto.setTraineeIds(Set.of(2L));
        trainerDto.setSpecialization(202L);

        Trainee trainee = new Trainee();
        User user = new User();
        user.setUsername("Bob.Brown");
        user.setFirstName("Bob");
        user.setLastName("Brown");
        trainee.setUser(user);

        TrainingType type = new TrainingType();
        type.setId(202L);
        type.setName("Yoga");

        TrainerUpdateResponse mapped = new TrainerUpdateResponse();
        mapped.setActive(false);

        Mockito.when(trainerRestMapper.toTrainerUpdateResponse(trainerDto)).thenReturn(mapped);
        Mockito.when(traineeRepository.findById(2L)).thenReturn(Optional.of(trainee));
        Mockito.when(trainingTypeRepository.findById(202L)).thenReturn(Optional.of(type));

        TrainerUpdateResponse response = service.getTrainerUpdateResponse(trainerDto);

        Assertions.assertEquals("Yoga", response.getSpecialization());
        Assertions.assertEquals(1, response.getTrainees().size());
    }

    @Test
    void getGetTrainerTrainingResponse_shouldMapAllFields() {
        TrainingDto dto = new TrainingDto();
        dto.setTraineeId(3L);
        dto.setTrainingTypeId(303L);

        Trainee trainee = new Trainee();
        User user = new User();
        user.setUsername("trainee3");
        trainee.setUser(user);

        TrainingType type = new TrainingType();
        type.setId(303L);
        type.setName("Cardio");

        GetTrainerTrainingResponse mapped = new GetTrainerTrainingResponse();
        mapped.setName("Session");

        Mockito.when(trainerRestMapper.toGetTrainerTrainingResponse(dto)).thenReturn(mapped);
        Mockito.when(traineeRepository.findById(3L)).thenReturn(Optional.of(trainee));
        Mockito.when(trainingTypeRepository.findById(303L)).thenReturn(Optional.of(type));

        GetTrainerTrainingResponse response = service.getGetTrainerTrainingResponse(dto);

        Assertions.assertEquals("trainee3", response.getTraineeUsername());
        Assertions.assertEquals("Cardio", response.getTrainingType());
    }

    @Test
    void getTrainerDto_shouldReturnDtoWithResolvedSpecialization() {
        TrainerCreateRequest request = new TrainerCreateRequest();
        request.setFirstName("John");
        request.setLastName("Doe");
        request.setSpecialization("Pilates");

        TrainerDto dto = new TrainerDto();

        TrainingType type = new TrainingType();
        type.setId(404L);
        type.setName("Pilates");

        Mockito.when(trainerRestMapper.toTrainerDto(request)).thenReturn(dto);
        Mockito.when(trainingTypeRepository.findByName("Pilates")).thenReturn(Optional.of(type));

        TrainerDto result = service.getTrainerDto(request);

        Assertions.assertEquals(404L, result.getSpecialization());
    }
}

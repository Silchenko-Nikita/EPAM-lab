package com.epam.service.impl;

import com.epam.module.dto.*;
import com.epam.module.entity.Trainer;
import com.epam.module.entity.TrainingType;
import com.epam.module.entity.User;
import com.epam.service.impl.mapper.TraineeRestMapper;
import com.epam.storage.TrainerRepository;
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
class TraineeMapperHandlerServiceImplTest {

    @Mock
    private TrainerRepository trainerRepository;

    @Mock
    private TrainingTypeRepository trainingTypeRepository;

    @Mock
    private TraineeRestMapper traineeRestMapper;

    @InjectMocks
    private TraineeMapperHandlerServiceImpl traineeMapperHandlerService;

    @Test
    void getGetTraineeResponse_shouldMapCorrectly() {
        TraineeDto traineeDto = new TraineeDto();
        traineeDto.setTrainerIds(Set.of(1L));

        Trainer trainer = new Trainer();
        User trainerUser = new User();
        trainerUser.setUsername("John.Doe");
        trainerUser.setFirstName("John");
        trainerUser.setLastName("Doe");
        trainer.setUser(trainerUser);

        TrainingType specialization = new TrainingType();
        specialization.setId(10L);
        specialization.setName("Yoga");
        trainer.setSpecialization(specialization);

        traineeDto.setTrainerIds(Set.of(1L));

        GetTraineeResponse mapped = new GetTraineeResponse();

        Mockito.when(trainerRepository.findById(1L)).thenReturn(Optional.of(trainer));
        Mockito.when(trainingTypeRepository.findById(10L)).thenReturn(Optional.of(specialization));
        Mockito.when(traineeRestMapper.toGetTraineeResponse(traineeDto)).thenReturn(mapped);

        GetTraineeResponse response = traineeMapperHandlerService.getGetTraineeResponse(traineeDto);

        Assertions.assertNotNull(response);
        Assertions.assertEquals(1, response.getTrainers().size());
    }

    @Test
    void getTraineeUpdateResponse_shouldMapCorrectly() {
        TraineeDto traineeDto = new TraineeDto();
        traineeDto.setTrainerIds(Set.of(2L));

        Trainer trainer = new Trainer();
        User user = new User();
        user.setUsername("Jane.Smith");
        user.setFirstName("Jane");
        user.setLastName("Smith");
        trainer.setUser(user);

        TrainingType specialization = new TrainingType();
        specialization.setId(11L);
        specialization.setName("Boxing");
        trainer.setSpecialization(specialization);

        TraineeUpdateResponse updateResponse = new TraineeUpdateResponse();

        Mockito.when(trainerRepository.findById(2L)).thenReturn(Optional.of(trainer));
        Mockito.when(trainingTypeRepository.findById(11L)).thenReturn(Optional.of(specialization));
        Mockito.when(traineeRestMapper.toTraineeUpdateResponse(traineeDto)).thenReturn(updateResponse);

        TraineeUpdateResponse response = traineeMapperHandlerService.getTraineeUpdateResponse(traineeDto);

        Assertions.assertNotNull(response);
        Assertions.assertEquals(1, response.getTrainers().size());
    }

    @Test
    void getGetTraineeTrainingResponse_shouldMapCorrectly() {
        TrainingDto trainingDto = new TrainingDto();
        trainingDto.setTrainerId(5L);
        trainingDto.setTrainingTypeId(100L);

        GetTraineeTrainingResponse mapped = new GetTraineeTrainingResponse();
        mapped.setName("Morning Run");

        Trainer trainer = new Trainer();
        User trainerUser = new User();
        trainerUser.setUsername("trainer5");
        trainer.setUser(trainerUser);

        TrainingType trainingType = new TrainingType();
        trainingType.setName("Cardio");

        Mockito.when(traineeRestMapper.toGetTraineeTrainingResponse(trainingDto)).thenReturn(mapped);
        Mockito.when(trainerRepository.findById(5L)).thenReturn(Optional.of(trainer));
        Mockito.when(trainingTypeRepository.findById(100L)).thenReturn(Optional.of(trainingType));

        GetTraineeTrainingResponse response = traineeMapperHandlerService.getGetTraineeTrainingResponse(trainingDto);

        Assertions.assertNotNull(response);
        Assertions.assertEquals("trainer5", response.getTrainerUsername());
        Assertions.assertEquals("Cardio", response.getTrainingType());
    }

    @Test
    void getGetTraineeResponseTrainer_shouldMapCorrectly() {
        TrainerDto trainerDto = new TrainerDto();
        trainerDto.setUsername("TFirst.TLast");
        trainerDto.setFirstName("TFirst");
        trainerDto.setLastName("TLast");
        trainerDto.setSpecialization(77L);

        TrainingType specialization = new TrainingType();
        specialization.setName("Strength");

        Mockito.when(trainingTypeRepository.findById(77L)).thenReturn(Optional.of(specialization));

        GetTraineeTrainerResponse response = traineeMapperHandlerService.getGetTraineeResponseTrainer(trainerDto);

        Assertions.assertNotNull(response);
        Assertions.assertEquals("Strength", response.getSpecialization());
        Assertions.assertEquals("TFirst", response.getFirstName());
        Assertions.assertEquals("TLast", response.getLastName());
    }
}

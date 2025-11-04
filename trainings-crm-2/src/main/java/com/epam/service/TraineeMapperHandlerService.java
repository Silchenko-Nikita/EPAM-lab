package com.epam.service;

import com.epam.module.dto.*;

public interface TraineeMapperHandlerService {
    GetTraineeResponse getGetTraineeResponse(TraineeDto traineeDto);
    TraineeUpdateResponse getTraineeUpdateResponse(TraineeDto traineeDto);
    GetTraineeTrainingResponse getGetTraineeTrainingResponse(TrainingDto trainingDto);
    GetTraineeTrainerResponse getGetTraineeResponseTrainer(TrainerDto trainerDto);
}

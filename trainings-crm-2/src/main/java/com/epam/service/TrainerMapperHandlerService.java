package com.epam.service;

import com.epam.module.dto.*;

public interface TrainerMapperHandlerService {
    GetTrainerResponse getGetTrainerResponse(TrainerDto trainerDto);
    GetTrainerTrainingResponse getGetTrainerTrainingResponse(TrainingDto trainingDto);
    TrainerUpdateResponse getTrainerUpdateResponse(TrainerDto trainerDto);
    TrainerDto getTrainerDto(TrainerCreateRequest trainerCreateDto);
}

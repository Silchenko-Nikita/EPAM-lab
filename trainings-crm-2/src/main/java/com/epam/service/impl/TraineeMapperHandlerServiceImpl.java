package com.epam.service.impl;

import com.epam.service.impl.mapper.TraineeRestMapper;
import com.epam.module.dto.*;
import com.epam.module.entity.TrainingType;
import com.epam.service.TraineeMapperHandlerService;
import com.epam.storage.TrainerRepository;
import com.epam.storage.TrainingTypeRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TraineeMapperHandlerServiceImpl implements TraineeMapperHandlerService {
    private final TrainerRepository trainerRepository;
    private final TrainingTypeRepository trainingTypeRepository;
    private final TraineeRestMapper traineeRestMapper;

    @Override
    public GetTraineeResponse getGetTraineeResponse(TraineeDto traineeDto) {
        GetTraineeResponse dto = traineeRestMapper.toGetTraineeResponse(traineeDto);
        dto.setTrainers(getTrainersSet(traineeDto));

        return dto;
    }

    @Override
    public TraineeUpdateResponse getTraineeUpdateResponse(TraineeDto traineeDto) {
        TraineeUpdateResponse dto = traineeRestMapper.toTraineeUpdateResponse(traineeDto);
        dto.setTrainers(getTrainersSet(traineeDto));

        return dto;
    }

    @Override
    public GetTraineeTrainingResponse getGetTraineeTrainingResponse(TrainingDto trainingDto) {
        GetTraineeTrainingResponse dto = traineeRestMapper.toGetTraineeTrainingResponse(trainingDto);

        dto.setTrainerUsername(getTrainerUsername(trainingDto.getTrainerId()));
        dto.setTrainingType(getTrainingTypeName(trainingDto.getTrainingTypeId()));

        return dto;
    }

    @Override
    public GetTraineeTrainerResponse getGetTraineeResponseTrainer(TrainerDto trainerDto) {
        GetTraineeTrainerResponse dto = new GetTraineeTrainerResponse();

        dto.setUsername(trainerDto.getUsername());
        dto.setFirstName(trainerDto.getFirstName());
        dto.setLastName(trainerDto.getLastName());
        dto.setSpecialization(trainingTypeRepository.findById(trainerDto.getSpecialization())
                .orElseThrow(EntityNotFoundException::new).getName());

        return dto;
    }

    private String getTrainingTypeName(Long trainingTypeId) {
        return trainingTypeRepository.findById(trainingTypeId).orElseThrow(EntityNotFoundException::new).getName();
    }

    private String getTrainerUsername(Long trainerId) {
        return trainerRepository.findById(trainerId)
                .map(t -> t.getUser().getUsername())
                .orElse(null);
    }

    private Set<GetTraineeTrainerResponse> getTrainersSet(TraineeDto traineeDto) {
        return traineeDto.getTrainerIds().stream()
                .map(trainerRepository::findById)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .map(trainer -> {
                    GetTraineeTrainerResponse trainerDto = new GetTraineeTrainerResponse();
                    trainerDto.setUsername(trainer.getUser().getUsername());
                    trainerDto.setFirstName(trainer.getUser().getFirstName());
                    trainerDto.setLastName(trainer.getUser().getLastName());
                    trainerDto.setSpecialization(trainingTypeRepository.findById(trainer.getSpecialization().getId())
                            .map(TrainingType::getName).orElse(null));
                    return trainerDto;
                })
                .collect(Collectors.toSet());
    }
}

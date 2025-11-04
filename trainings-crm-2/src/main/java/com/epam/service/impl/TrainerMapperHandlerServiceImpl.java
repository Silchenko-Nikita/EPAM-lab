package com.epam.service.impl;
import com.epam.module.dto.*;
import com.epam.service.TrainerMapperHandlerService;
import com.epam.service.impl.mapper.TrainerRestMapper;
import com.epam.storage.TraineeRepository;
import com.epam.storage.TrainingTypeRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TrainerMapperHandlerServiceImpl implements TrainerMapperHandlerService {
    private final TraineeRepository traineeRepository;
    private final TrainingTypeRepository trainingTypeRepository;
    private final TrainerRestMapper trainerRestMapper;

    @Override
    public GetTrainerResponse getGetTrainerResponse(TrainerDto trainerDto) {
        GetTrainerResponse dto = trainerRestMapper.toGetTrainerResponse(trainerDto);
        dto.setTrainees(getTraineesSet(trainerDto));
        dto.setSpecialization(getTrainingTypeName(trainerDto.getSpecialization()));

        return dto;
    }

    @Override
    public TrainerUpdateResponse getTrainerUpdateResponse(TrainerDto trainerDto) {
        TrainerUpdateResponse dto = trainerRestMapper.toTrainerUpdateResponse(trainerDto);
        dto.setTrainees(getTraineesSet(trainerDto));
        dto.setSpecialization(getTrainingTypeName(trainerDto.getSpecialization()));

        return dto;
    }

    @Override
    public GetTrainerTrainingResponse getGetTrainerTrainingResponse(TrainingDto trainingDto) {
        GetTrainerTrainingResponse dto = trainerRestMapper.toGetTrainerTrainingResponse(trainingDto);

        dto.setTraineeUsername(getTraineeUsername(trainingDto.getTraineeId()));
        dto.setTrainingType(getTrainingTypeName(trainingDto.getTrainingTypeId()));

        return dto;
    }

    @Override
    public TrainerDto getTrainerDto(TrainerCreateRequest trainerCreateDto) {
        TrainerDto dto = trainerRestMapper.toTrainerDto(trainerCreateDto);

        dto.setSpecialization(getTrainingTypeId(trainerCreateDto.getSpecialization()));

        return dto;
    }

    private String getTrainingTypeName(Long trainingTypeId) {
        return trainingTypeRepository.findById(trainingTypeId).orElseThrow(EntityNotFoundException::new).getName();
    }

    private Long getTrainingTypeId(String name) {
        return trainingTypeRepository.findByName(name).orElseThrow(EntityNotFoundException::new).getId();
    }

    private String getTraineeUsername(Long traineeId) {
        return traineeRepository.findById(traineeId)
                .map(t -> t.getUser().getUsername())
                .orElse(null);
    }
    private Set<GetTrainerTraineeResponse> getTraineesSet(TrainerDto trainerDto) {
        return trainerDto.getTraineeIds().stream()
                .map(traineeRepository::findById)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .map(trainer -> {
                    GetTrainerTraineeResponse traineeDto = new GetTrainerTraineeResponse();
                    traineeDto.setUsername(trainer.getUser().getUsername());
                    traineeDto.setFirstName(trainer.getUser().getFirstName());
                    traineeDto.setLastName(trainer.getUser().getLastName());
                    return traineeDto;
                })
                .collect(Collectors.toSet());
    }
}

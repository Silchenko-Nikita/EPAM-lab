package com.epam.service.impl;
import com.epam.service.impl.mapper.TrainingRestMapper;
import com.epam.module.dto.TrainingCreateRequest;
import com.epam.module.dto.TrainingDto;
import com.epam.module.entity.Trainee;
import com.epam.module.entity.Trainer;
import com.epam.module.entity.TrainingType;
import com.epam.service.TrainingMapperHandlerService;
import com.epam.storage.*;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TrainingMapperHandlerServiceImpl implements TrainingMapperHandlerService {
    private final TraineeRepository traineeRepository;
    private final TrainerRepository trainerRepository;
    private final TrainingTypeRepository trainingTypeRepository;
    private final TrainingRestMapper trainingRestMapper;

    @Override
    public TrainingDto getTraining(TrainingCreateRequest trainingCreateRequest) {
        TrainingDto dto = trainingRestMapper.toTraineeDto(trainingCreateRequest);

        dto.setTraineeId(getTraineeId(trainingCreateRequest.getTraineeUsername()));
        dto.setTrainerId(getTrainerId(trainingCreateRequest.getTrainerUsername()));
        dto.setTrainingTypeId(getTrainingTypeId(trainingCreateRequest.getTrainingType()));

        return dto;
    }

    private Long getTraineeId(String username) {
        return traineeRepository.findByUserUsername(username)
                .map(Trainee::getId)
                .orElseThrow(EntityNotFoundException::new);
    }

    private Long getTrainerId(String username) {
        return trainerRepository.findByUserUsername(username)
                .map(Trainer::getId)
                .orElseThrow(EntityNotFoundException::new);
    }

    private Long getTrainingTypeId(String name) {
        return trainingTypeRepository.findByName(name)
                .map(TrainingType::getId)
                .orElseThrow(EntityNotFoundException::new);
    }
}

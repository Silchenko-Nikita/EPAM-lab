package com.epam.service.impl;

import com.epam.controller.dto.TrainingActionRequest;
import com.epam.module.entity.Trainer;
import com.epam.module.entity.Training;
import com.epam.service.TrainingService;
import com.epam.service.impl.mapper.TrainingMapper;
import com.epam.storage.TrainerRepository;
import com.epam.storage.TrainingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class TrainingServiceImpl implements TrainingService {
    private final TrainingRepository trainingRepository;
    private final TrainerRepository trainerRepository;
    private final TrainingMapper trainingMapper;

    @Override
    public HandleActionRequestResult handleActionRequest(TrainingActionRequest trainingActionRequest) {
        Optional<Trainer> trainerOptional = trainerRepository.findByUsername(
                trainingActionRequest.getTrainerUsername());

        if (trainingActionRequest.getActionType() == TrainingActionRequest.ActionType.ADD) {
           return addTraining(trainingActionRequest, trainerOptional);
        } else if (trainingActionRequest.getActionType() == TrainingActionRequest.ActionType.DELETE) {
            return deleteTraining(trainingActionRequest, trainerOptional);
        }

        return HandleActionRequestResult.NO_ACTION;
    }

    private HandleActionRequestResult addTraining(TrainingActionRequest trainingActionRequest,
                                                  Optional<Trainer> trainerOptional) {
        if (trainerOptional.isPresent()) {
            if (trainingRepository.existsOverlap(trainerOptional.get().getId(),
                    trainingActionRequest.getStartDate(),
                    trainingActionRequest.getStartDate().plusMinutes(trainingActionRequest.getDuration()))) {
                return HandleActionRequestResult.CONFLICTED;
            } else {
                trainingRepository.save(trainingMapper.toEntity(trainingActionRequest, trainerOptional.get()));
            }
        } else {
            trainingRepository.save(trainingMapper.toEntity(trainingActionRequest));
        }

        return HandleActionRequestResult.ADDED;
    }

    private HandleActionRequestResult deleteTraining(TrainingActionRequest trainingActionRequest,
                                                     Optional<Trainer> trainerOptional) {
        if (trainerOptional.isPresent()) {
            Optional<Training> trainingOptional = trainingRepository.findByStartDate(
                    trainingActionRequest.getStartDate());
            if (trainingOptional.isPresent()) {
                trainingRepository.deleteById(trainingOptional.get().getId());
                return HandleActionRequestResult.DELETED;
            } else {
                return HandleActionRequestResult.NOT_FOUND;
            }
        } else {
            return HandleActionRequestResult.NOT_FOUND;
        }
    }
}

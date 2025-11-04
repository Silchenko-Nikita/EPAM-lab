package com.epam.service.impl;

import com.epam.module.dto.TrainingActionRequest;
import com.epam.module.dto.TrainingCreateRequest;
import com.epam.module.dto.TrainingDto;
import com.epam.module.entity.Trainee;
import com.epam.module.entity.Trainer;
import com.epam.module.entity.Training;
import com.epam.service.TrainingMapperHandlerService;
import com.epam.service.TrainingService;
import com.epam.service.messaging.TrainingActionJmsClient;
import com.epam.service.messaging.command.TrainingActionCommand;
import com.epam.service.messaging.command.TrainingActionResultEvent;
import com.epam.service.messaging.exception.AggregatorUnavailableException;
import com.epam.service.messaging.exception.TrainingOverlapException;
import com.epam.service.impl.exception.DuplicateTrainingNameException;
import com.epam.service.impl.mapper.TrainingMapper;
import com.epam.storage.*;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.dao.DataIntegrityViolationException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Log4j2
@Service
@RequiredArgsConstructor
@Transactional(noRollbackFor = { AggregatorUnavailableException.class, TrainingOverlapException.class })
public class TrainingServiceImpl implements TrainingService {
    private final TrainingMapperHandlerService trainingMapperHandlerService;
    private final TrainingRepository trainingRepository;
    private final TrainerRepository trainerRepository;
    private final TrainingMapper trainingMapper;
    private final TrainingActionJmsClient trainingActionJmsClient;

    @Override
    public TrainingDto create(TrainingCreateRequest trainingCreateRequest) {
        return create(trainingMapperHandlerService.getTraining(trainingCreateRequest));
    }

    @Override
    public TrainingDto create(TrainingDto dto) {
        Training entity = trainingMapper.toEntity(dto);

        if (hasConflictOnCreation(entity)) {
            return null;
        }

        try {
            Training created = trainingRepository.save(entity);
            LOGGER.info("Training created with name {}", created.getName());

            TrainingActionRequest trainingActionRequest = mapTrainingToTrainingActionRequest(created);
            TrainingActionCommand cmd = trainingMapper.toCommand(trainingActionRequest);
            cmd.setActionType(TrainingActionCommand.ActionType.ADD);
            TrainingActionResultEvent event = trainingActionJmsClient.postTrainingAction(cmd);

            switch (event.getResult()) {
                case CONFLICTED -> {
                    throw new TrainingOverlapException("There is a conflict with existing entities on aggregator service");
                }
                case NOT_FOUND -> {
                    throw new EntityNotFoundException("Training not found in aggregator");
                }
                default -> {}
            }

            return trainingMapper.toDto(created);

        } catch (AggregatorUnavailableException ex) {
            LOGGER.warn("Aggregator over JMS unavailable: {}", ex.getMessage());
            throw ex;
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateTrainingNameException("");
        }
    }

    @Override
    public TrainingDto find(Long id) {
        return trainingRepository.findById(id)
                .map(trainingMapper::toDto)
                .orElseThrow(() -> new EntityNotFoundException("Training with id " + id + " not found"));
    }

    @Override
    public Page<TrainingDto> findAll(Pageable pageable) {
        return trainingRepository.findAll(pageable)
                .map(trainingMapper::toDto);
    }

    @Override
    public TrainingDto update(Long id, TrainingDto dto) {
        LOGGER.info("Updating training with id {}", id);
        Training updated = trainingRepository.save(trainingMapper.toEntity(dto));

        return trainingMapper.toDto(updated);
    }

    @Override
    public void delete(Long id) {
        Optional<Training> trainingOpt = trainingRepository.findById(id);
        Training training = trainingOpt.orElseThrow(() -> new EntityNotFoundException("Training with id " + id + " not found"));

        LOGGER.info("Deleting training with id {}", id);
        deleteTraining(training);
    }

    @Override
    public void delete(String name) {
        Optional<Training> trainingOpt = trainingRepository.findByName(name);
        Training training = trainingOpt.orElseThrow(() -> new EntityNotFoundException("Training with name " + name + " not found"));

        LOGGER.info("Deleting training with name {}", name);
        deleteTraining(training);
    }

    private void deleteTraining(Training training) {
        try {
            trainingRepository.deleteById(training.getId());
            LOGGER.info("Training deleted locally, id={}", training.getId());

            TrainingActionCommand cmd = trainingMapper.toCommandFromEntity(training);
            cmd.setActionType(TrainingActionCommand.ActionType.DELETE);

            TrainingActionResultEvent event = trainingActionJmsClient.postTrainingAction(cmd);

            switch (event.getResult()) {
                case NOT_FOUND -> {
                    throw new EntityNotFoundException("Training not found on aggregator service");
                }
                case CONFLICTED -> {
                    throw new TrainingOverlapException("Conflict on aggregator service during delete");
                }
                default -> {
                }
            }

        } catch (AggregatorUnavailableException ex) {
            LOGGER.warn("Aggregator over JMS unavailable: {}", ex.getMessage());
            throw ex;

        } catch (EmptyResultDataAccessException ex) {
            throw new EntityNotFoundException("Training not found locally");
        }
    }

    private boolean hasConflictOnCreation(Training entity) {
        LocalDateTime start = entity.getStartDate();
        LocalDateTime end = start.plusMinutes(entity.getDuration());

        Trainee trainee = entity.getTrainee();
        Trainer trainer = entity.getTrainer();

        List<Training> candidates = trainingRepository.findCandidatesForOverlap(trainee != null ? trainee.getId() : null,
                                                                                trainer != null ? trainer.getId() : null, end);

        for (Training t : candidates) {
            LocalDateTime existStart = t.getStartDate();
            LocalDateTime existEnd   = existStart.plusMinutes(t.getDuration());
            boolean overlap = existStart.isBefore(end) && existEnd.isAfter(start);
            if (overlap) {
                return true;
            }
        }
        return false;
    }

    private TrainingActionRequest mapTrainingToTrainingActionRequest(Training training) {
        Optional<Trainer> trainerOptional = trainerRepository.findById(training.getTrainer().getId());
        Trainer trainer = trainerOptional.orElseThrow(EntityNotFoundException::new);

        TrainingActionRequest trainingActionRequest = new TrainingActionRequest();
        trainingActionRequest.setTrainerUsername(trainer.getUser().getUsername());
        trainingActionRequest.setTrainerFirstName(trainer.getUser().getFirstName());
        trainingActionRequest.setTrainerLastName(trainer.getUser().getLastName());
        trainingActionRequest.setTrainerActive(trainer.getUser().isActive());
        trainingActionRequest.setStartDate(training.getStartDate());
        trainingActionRequest.setDuration(training.getDuration());
        return trainingActionRequest;
    }
}

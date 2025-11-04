package com.epam.service.impl;

import com.epam.module.dto.*;
import com.epam.module.entity.Trainee;
import com.epam.module.entity.Trainer;
import com.epam.service.TraineeService;
import com.epam.service.impl.mapper.TraineeMapper;
import com.epam.service.impl.mapper.TrainerMapper;
import com.epam.service.impl.mapper.TrainingMapper;
import com.epam.service.profile.CredentialsProvider;
import com.epam.storage.TraineeRepository;
import com.epam.storage.TrainerRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Log4j2
@Service
@RequiredArgsConstructor
@Transactional
public class TraineeServiceImpl implements TraineeService {
    private final TraineeRepository traineeRepository;
    private final TrainerRepository trainerRepository;
    private final CredentialsProvider credentialsProvider;
    private final TraineeMapper traineeMapper;
    private final TrainerMapper trainerMapper;
    private final TrainingMapper trainingMapper;

    @Override
    public TraineeDto create(TraineeDto dto) {
        Trainee entity = traineeMapper.toEntity(dto);

        String rawPassword = credentialsProvider.provideUsernameAndPasswordToUser(entity.getUser(), dto);

        Trainee created = traineeRepository.save(entity);
        LOGGER.info("Trainee created with id {}", created.getId());

        TraineeDto traineeDto = traineeMapper.toDto(created);
        traineeDto.setPassword(rawPassword);
        return traineeDto;
    }

    @Override
    public TraineeDto find(Long id) {
        return traineeRepository.findById(id)
                .map(traineeMapper::toDto)
                .orElseThrow(() -> new EntityNotFoundException("Trainee with id " + id + " not found"));
    }

    @Override
    public TraineeDto findByUsername(String username) {
        return traineeRepository.findByUserUsername(username)
                .map(traineeMapper::toDto)
                .orElseThrow(EntityNotFoundException::new);
    }

    @Override
    public Page<TraineeDto> findAll(Pageable pageable) {
        return traineeRepository.findAll(pageable)
                .map(traineeMapper::toDto);
    }

    @Override
    public List<TrainingDto> findTrainings(TrainingsRequest requestDto) {
        return traineeRepository.findTrainings(requestDto.getUsername(),
                                                requestDto.getStartDate(),
                                                requestDto.getEndDate(),
                                                requestDto.getTraineeOrTrainerUsername(),
                                                requestDto.getTrainingTypeName()).stream()
                .map(trainingMapper::toDto).collect(Collectors.toList());
    }

    @Override
    public List<TrainerDto> findUnassignedTrainers(String traineeUsername) {
        traineeRepository.findByUserUsername(traineeUsername);
        return traineeRepository.findUnassignedTrainers(traineeUsername).stream()
                .map(trainerMapper::toDto).collect(Collectors.toList());
    }

    @Override
    public TraineeDto update(Long id, TraineeDto dto) {
        LOGGER.info("Updating trainee with id {}", id);

        Trainee entity = traineeMapper.toEntity(dto);

        credentialsProvider.provideUsernameToUser(entity.getUser(), dto);
        dto.setUsername(entity.getUser().getUsername());

        Trainee updated = traineeRepository.save(traineeMapper.toEntity(dto));
        return traineeMapper.toDto(updated);
    }

    @Override
    public TraineeDto update(String username, TraineeUpdateRequest updateDto) {
        LOGGER.info("Updating trainee with given username");

        TraineeDto existingTraineeDto = findByUsername(username);

        existingTraineeDto.setFirstName(updateDto.getFirstName());
        existingTraineeDto.setLastName(updateDto.getLastName());
        existingTraineeDto.setDateOfBirth(updateDto.getDateOfBirth());
        existingTraineeDto.setAddress(updateDto.getAddress());
        existingTraineeDto.setActive(updateDto.isActive());

        return update(existingTraineeDto.getId(), existingTraineeDto);
    }

    @Override
    public TraineeDto toggleActive(Long id) {
        Trainee trainee = traineeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Trainee not found with id: " + id));

        trainee.getUser().setActive(!trainee.getUser().isActive());

        Trainee updated = traineeRepository.save(trainee);

        LOGGER.info("Toggled active status for Trainee id {} to {}", id, trainee.getUser().isActive());
        return traineeMapper.toDto(updated);
    }

    @Override
    public TraineeDto toggleActive(String username) {
        Trainee trainee = traineeRepository.findByUserUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("Trainee not found with given username"));

        trainee.getUser().setActive(!trainee.getUser().isActive());

        Trainee updated = traineeRepository.save(trainee);

        LOGGER.info("Toggled active status for Trainee with given username to {}", trainee.getUser().isActive());
        return traineeMapper.toDto(updated);
    }

    @Override
    public TraineeDto updateTrainers(String username, Set<Long> newTrainerIds) {
        Trainee trainee = traineeRepository.findByUserUsername(username)
                .orElseThrow(() -> new NoSuchElementException("Trainee not found"));

        trainee.getTrainers().clear();

        if (newTrainerIds != null && !newTrainerIds.isEmpty()) {
            List<Trainer> newTrainers = trainerRepository.findAllById(newTrainerIds);
            trainee.getTrainers().addAll(newTrainers);
        }

        return traineeMapper.toDto(traineeRepository.save(trainee));
    }

    @Override
    public void delete(Long id) {
        LOGGER.info("Deleting trainee with id {}", id);
        traineeRepository.deleteById(id);
    }
}

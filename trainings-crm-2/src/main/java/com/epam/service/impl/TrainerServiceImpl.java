package com.epam.service.impl;

import com.epam.module.dto.*;
import com.epam.module.entity.Trainer;
import com.epam.service.TrainerService;
import com.epam.service.TrainingTypeService;
import com.epam.service.impl.mapper.TrainerMapper;
import com.epam.service.impl.mapper.TrainingMapper;
import com.epam.service.profile.CredentialsProvider;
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
public class TrainerServiceImpl implements TrainerService {
    private final TrainerRepository trainerRepository;
    private final TrainingTypeService trainingTypeService;
    private final CredentialsProvider credentialsProvider;
    private final TrainerMapper trainerMapper;
    private final TrainingMapper trainingMapper;

    @Override
    public TrainerDto create(TrainerDto dto) {
        Trainer entity = trainerMapper.toEntity(dto);

        String rawPassword = credentialsProvider.provideUsernameAndPasswordToUser(entity.getUser(), dto);

        Trainer created = trainerRepository.save(entity);
        LOGGER.info("Trainer created with id {}", created.getId());

        TrainerDto trainerDto = trainerMapper.toDto(created);
        trainerDto.setPassword(rawPassword);
        return trainerDto;
    }

    @Override
    public TrainerDto find(Long id) {
        return trainerRepository.findById(id)
                .map(trainerMapper::toDto)
                .orElseThrow(() -> new EntityNotFoundException("Trainer with id " + id + " not found"));
    }

    @Override
    public TrainerDto findByUsername(String username) {
        return trainerRepository.findByUserUsername(username)
                .map(trainerMapper::toDto)
                .orElseThrow(() -> new EntityNotFoundException("Trainer with username " + username + " not found"));
    }

    @Override
    public Page<TrainerDto> findAll(Pageable pageable) {
        return trainerRepository.findAll(pageable)
                .map(trainerMapper::toDto);
    }

    @Override
    public List<TrainingDto> findTrainings(TrainingsRequest requestDto) {
        return trainerRepository.findTrainings(requestDto.getUsername(),
                                                requestDto.getStartDate(),
                                                requestDto.getEndDate(),
                                                requestDto.getTraineeOrTrainerUsername(),
                                                requestDto.getTrainingTypeName()).stream()
                .map(trainingMapper::toDto).collect(Collectors.toList());
    }

    @Override
    public TrainerDto update(Long id, TrainerDto dto) {
        LOGGER.info("Updating trainer with id {}", id);

        Trainer entity = trainerMapper.toEntity(dto);

        credentialsProvider.provideUsernameToUser(entity.getUser(), dto);
        dto.setUsername(entity.getUser().getUsername());

        Trainer updated = trainerRepository.save(trainerMapper.toEntity(dto));
        return trainerMapper.toDto(updated);
    }

    @Override
    public TrainerDto update(String username, TrainerUpdateRequest updateDto) {
        LOGGER.info("Updating trainee with given username");

        TrainerDto existingTrainerDto = findByUsername(username);

        existingTrainerDto.setFirstName(updateDto.getFirstName());
        existingTrainerDto.setLastName(updateDto.getLastName());
        existingTrainerDto.setSpecialization(trainingTypeService.findByName(updateDto.getSpecialization()).getId());
        existingTrainerDto.setActive(updateDto.isActive());

        return update(existingTrainerDto.getId(), existingTrainerDto);
    }

    @Override
    public TrainerDto toggleActive(Long id) {
        Trainer trainer = trainerRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Trainer not found with id: " + id));

        trainer.getUser().setActive(!trainer.getUser().isActive());

        Trainer updated = trainerRepository.save(trainer);

        LOGGER.info("Toggled active status for Trainer id {} to {}", id, trainer.getUser().isActive());
        return trainerMapper.toDto(updated);
    }

    @Override
    public TrainerDto toggleActive(String username) {
        Trainer trainer = trainerRepository.findByUserUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("Trainer not found with given username"));

        trainer.getUser().setActive(!trainer.getUser().isActive());

        Trainer updated = trainerRepository.save(trainer);

        LOGGER.info("Toggled active status for Trainer with given username to {}", trainer.getUser().isActive());
        return trainerMapper.toDto(updated);
    }

    @Override
    public void delete(Long id) {
        LOGGER.info("Deleting trainer with id {}", id);
        trainerRepository.deleteById(id);
    }
}

package com.epam.service.impl;

import com.epam.module.dto.*;
import com.epam.module.entity.*;
import com.epam.service.TrainingTypeService;
import com.epam.service.impl.mapper.TrainerMapper;
import com.epam.service.impl.mapper.TrainingMapper;
import com.epam.service.profile.CredentialsProvider;
import com.epam.storage.TrainerRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TrainerServiceImplTest {
    @Mock
    private TrainerRepository trainerRepository;

    @Mock
    private TrainingTypeService trainingTypeService;

    @Mock
    private CredentialsProvider credentialsProvider;

    @Mock
    private TrainerMapper trainerMapper;

    @Mock
    private TrainingMapper trainingMapper;

    @InjectMocks
    private TrainerServiceImpl trainerService;

    @Test
    void testCreate_success() {
        TrainingType trainingType = new TrainingType();
        trainingType.setId(2L);

        TrainerDto dto = new TrainerDto();
        dto.setFirstName("John");
        dto.setLastName("Doe");
        dto.setSpecialization(trainingType.getId());

        Trainer entity = new Trainer();
        entity.setId(1L);
        entity.setSpecialization(trainingType);

        Trainer created = new Trainer();
        created.setId(1L);
        created.setSpecialization(trainingType);

        User user = new User();
        user.setUsername("John.Doe");
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setPassword("password12");
        user.setActive(true);

        created.setUser(user);

        when(trainerMapper.toEntity(dto)).thenReturn(entity);
        when(trainerMapper.toDto(created)).thenReturn(dto);

        when(trainerRepository.save(any(Trainer.class))).thenReturn(entity);

        TrainerDto result = trainerService.create(dto);

        assertNotNull(result);
        assertEquals(dto.getSpecialization(), result.getSpecialization());
        verify(credentialsProvider).provideUsernameAndPasswordToUser(eq(entity.getUser()), eq(dto));
        verify(trainerRepository).save(entity);
        verify(trainerMapper).toEntity(dto);
        verify(trainerMapper).toDto(created);
    }

    @Test
    void testFind_found() {
        Trainer trainer = new Trainer();
        trainer.setId(1L);

        TrainingType trainingType = new TrainingType();
        trainingType.setId(2L);
        trainingType.setName("Yoga");
        trainer.setSpecialization(trainingType);

        TrainerDto dto = new TrainerDto();
        dto.setSpecialization(trainingType.getId());

        when(trainerRepository.findById(1L)).thenReturn(Optional.of(trainer));
        when(trainerMapper.toDto(trainer)).thenReturn(dto);

        TrainerDto result = trainerService.find(1L);
        assertEquals(trainer.getSpecialization().getId(), result.getSpecialization());
    }

    @Test
    void testFind_notFound() {
        when(trainerRepository.findById(999L)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class, () -> {
            trainerService.find(999L);
        });

        assertEquals("Trainer with id 999 not found", exception.getMessage());
    }

    @Test
    void testFindAll() {
        Trainer trainer = new Trainer();
        trainer.setId(1L);
        Page<Trainer> trainerPage = new PageImpl<>(Collections.singletonList(trainer));

        TrainerDto dto = new TrainerDto();
        dto.setId(1L);

        when(trainerRepository.findAll(Pageable.unpaged())).thenReturn(trainerPage);
        when(trainerMapper.toDto(trainer)).thenReturn(dto);

        Page<TrainerDto> result = trainerService.findAll(Pageable.unpaged());
        assertEquals(1, result.getContent().size());
    }

    @Test
    void testFindByUsername_found() {
        Trainer trainer = new Trainer();
        trainer.setId(1L);
        TrainerDto dto = new TrainerDto();
        dto.setId(1L);

        when(trainerRepository.findByUserUsername("John.Doe")).thenReturn(Optional.of(trainer));
        when(trainerMapper.toDto(trainer)).thenReturn(dto);

        TrainerDto result = trainerService.findByUsername("John.Doe");
        assertEquals(1L, result.getId());
    }

    @Test
    void testFindByUsername_notFound() {
        when(trainerRepository.findByUserUsername("John.Doe")).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> trainerService.findByUsername("John.Doe"));
    }

    @Test
    void testFindTrainings_returnsMappedDtos() {
        List<Training> trainings = List.of(new Training(), new Training());
        when(trainerRepository.findTrainings(any(), any(), any(), any(), any())).thenReturn(trainings);

        when(trainingMapper.toDto(any(Training.class))).thenReturn(new TrainingDto());

        TrainingsRequest trainingsRequest = new TrainingsRequest();
        trainingsRequest.setUsername("John.Doe");
        trainingsRequest.setStartDate(null);
        trainingsRequest.setEndDate(null);
        trainingsRequest.setTraineeOrTrainerUsername(null);
        trainingsRequest.setTrainingTypeName(null);

        List<TrainingDto> result = trainerService.findTrainings(trainingsRequest);
        assertEquals(2, result.size());
    }


    @Test
    void testUpdate_success() {
        TrainerDto dto = new TrainerDto();
        dto.setId(1L);

        TrainingType trainingType = new TrainingType();
        trainingType.setId(2L);
        trainingType.setName("Yoga");

        dto.setSpecialization(trainingType.getId());

        Trainer entity = new Trainer();
        entity.setSpecialization(trainingType);

        User user = new User();
        user.setUsername("John.Doe");
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setPassword("password12");
        user.setActive(true);

        entity.setUser(user);

        Trainer updated = new Trainer();
        updated.setId(1L);
        updated.setSpecialization(trainingType);

        user = new User();
        user.setUsername("John.Doe");
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setPassword("password12");
        user.setActive(true);

        updated.setUser(user);

        TrainerDto resultDto = new TrainerDto();
        resultDto.setSpecialization(trainingType.getId());

        when(trainerMapper.toEntity(dto)).thenReturn(entity);
        when(trainerRepository.save(any(Trainer.class))).thenReturn(updated);
        when(trainerMapper.toDto(updated)).thenReturn(resultDto);

        TrainerDto result = trainerService.update(1L, dto);
        assertEquals(trainingType.getId(), result.getSpecialization());
    }

    @Test
    void testUpdate_shouldUpdateFieldsCorrectly() {
        String username = "john.doe";

        Trainer existingTrainer = new Trainer();
        User user = new User();
        existingTrainer.setId(1L);
        user.setUsername(username);
        user.setFirstName("OldFirst");
        user.setLastName("OldLast");
        TrainingType trainingType = new TrainingType();
        trainingType.setId(1L);
        trainingType.setName("Yoga");
        existingTrainer.setSpecialization(trainingType);
        user.setActive(true);

        existingTrainer.setUser(user);

        TrainerDto mappedDto = new TrainerDto();
        mappedDto.setId(1L);
        mappedDto.setUsername(username);
        mappedDto.setFirstName("OldFirst");
        mappedDto.setLastName("OldLast");
        mappedDto.setSpecialization(1L);
        mappedDto.setActive(true);

        TrainerUpdateRequest updateRequest = new TrainerUpdateRequest();
        updateRequest.setUsername(username);
        updateRequest.setFirstName("NewFirst");
        updateRequest.setLastName("NewLast");
        updateRequest.setSpecialization("Yoga");
        updateRequest.setActive(false);

        TrainingTypeDto trainingTypeDto = new TrainingTypeDto();
        trainingTypeDto.setId(1L);
        trainingTypeDto.setName("Yoga");

        when(trainerRepository.findByUserUsername(username)).thenReturn(Optional.of(existingTrainer));
        when(trainerMapper.toDto(existingTrainer)).thenReturn(mappedDto);
        when(trainerMapper.toEntity(any(TrainerDto.class))).thenReturn(existingTrainer);
        when(trainerRepository.save(any(Trainer.class))).thenReturn(existingTrainer);
        when(trainingTypeService.findByName("Yoga")).thenReturn(trainingTypeDto);

        doNothing().when(credentialsProvider).provideUsernameToUser(any(), any());

        TrainerDto result = trainerService.update(username, updateRequest);

        assertEquals("NewFirst", result.getFirstName());
        assertEquals("NewLast", result.getLastName());
        assertEquals(1L, result.getSpecialization());
        assertFalse(result.isActive());
    }

    @Test
    void testToggleActive_success() {
        Trainer trainer = new Trainer();
        User user = new User();
        user.setActive(true);
        trainer.setUser(user);

        when(trainerRepository.findById(1L)).thenReturn(Optional.of(trainer));
        when(trainerRepository.save(any())).thenReturn(trainer);
        when(trainerMapper.toDto(trainer)).thenReturn(new TrainerDto());

        TrainerDto result = trainerService.toggleActive(1L);
        assertNotNull(result);
        assertFalse(trainer.getUser().isActive());

        result = trainerService.toggleActive(1L);
        assertNotNull(result);
        assertTrue(trainer.getUser().isActive());
    }

    @Test
    void testToggleActive_notFound() {
        when(trainerRepository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> trainerService.toggleActive(999L));
    }

    @Test
    void testToggleActive_byUsername_success() {
        Trainer trainer = new Trainer();
        User user = new User();
        user.setActive(true);
        trainer.setUser(user);

        when(trainerRepository.findByUserUsername("John.Doe")).thenReturn(Optional.of(trainer));
        when(trainerRepository.save(any())).thenReturn(trainer);
        when(trainerMapper.toDto(trainer)).thenReturn(new TrainerDto());

        TrainerDto result = trainerService.toggleActive("John.Doe");
        assertNotNull(result);
        assertFalse(trainer.getUser().isActive());

        result = trainerService.toggleActive("John.Doe");
        assertNotNull(result);
        assertTrue(trainer.getUser().isActive());
    }

    @Test
    void testToggleActive_byUsername_notFound() {
        when(trainerRepository.findByUserUsername("notfound")).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> trainerService.toggleActive("notfound"));
    }

    @Test
    void testDelete_success() {
        trainerService.delete(1L);
        verify(trainerRepository).deleteById(1L);
    }
}

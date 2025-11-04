package com.epam.service.impl;

import com.epam.module.dto.*;
import com.epam.module.entity.Trainee;
import com.epam.module.entity.Trainer;
import com.epam.module.entity.Training;
import com.epam.module.entity.User;
import com.epam.service.impl.mapper.TraineeMapper;
import com.epam.service.impl.mapper.TrainerMapper;
import com.epam.service.impl.mapper.TrainingMapper;
import com.epam.service.profile.CredentialsProvider;
import com.epam.storage.TraineeRepository;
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

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TraineeServiceImplTest {
    @Mock
    private TraineeRepository traineeRepository;

    @Mock
    private TrainerRepository trainerRepository;

    @Mock
    private CredentialsProvider credentialsProvider;

    @Mock
    private TraineeMapper traineeMapper;

    @Mock
    private TrainerMapper trainerMapper;

    @Mock
    private TrainingMapper trainingMapper;

    @InjectMocks
    private TraineeServiceImpl traineeService;

    @Test
    void testCreate_success() {
        TraineeDto dto = new TraineeDto();
        dto.setFirstName("John");
        dto.setLastName("Doe");
        dto.setDateOfBirth(LocalDate.of(1990, 1, 1));
        dto.setAddress("123 Street");

        Trainee entity = new Trainee();
        entity.setDateOfBirth(dto.getDateOfBirth());
        entity.setAddress(dto.getAddress());

        Trainee created = new Trainee();
        created.setId(1L);
        created.setDateOfBirth(dto.getDateOfBirth());
        created.setAddress(dto.getAddress());

        User user = new User();
        user.setUsername("John.Doe");
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setPassword("password12");
        user.setActive(true);

        created.setUser(user);

        when(traineeMapper.toEntity(dto)).thenReturn(entity);
        when(traineeRepository.save(entity)).thenReturn(created);
        when(traineeMapper.toDto(created)).thenReturn(dto);

        TraineeDto result = traineeService.create(dto);

        assertNotNull(result);
        assertEquals(dto.getDateOfBirth(), result.getDateOfBirth());
        assertEquals(dto.getAddress(), result.getAddress());
        verify(credentialsProvider).provideUsernameAndPasswordToUser(eq(entity.getUser()), eq(dto));
        verify(traineeRepository).save(entity);
        verify(traineeMapper).toEntity(dto);
        verify(traineeMapper).toDto(created);
    }

    @Test
    void testFind_found() {
        Trainee trainee = new Trainee();
        trainee.setId(1L);
        trainee.setDateOfBirth(LocalDate.of(2000, 1, 1));

        TraineeDto dto = new TraineeDto();
        dto.setDateOfBirth(trainee.getDateOfBirth());

        when(traineeRepository.findById(1L)).thenReturn(Optional.of(trainee));
        when(traineeMapper.toDto(trainee)).thenReturn(dto);

        TraineeDto result = traineeService.find(1L);
        assertEquals(dto.getDateOfBirth(), result.getDateOfBirth());
    }

    @Test
    void testFind_notFound() {
        when(traineeRepository.findById(999L)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class, () -> {
            traineeService.find(999L);
        });

        assertEquals("Trainee with id 999 not found", exception.getMessage());
    }

    @Test
    void testFindAll() {
        Trainee trainee = new Trainee();
        trainee.setId(1L);
        Page<Trainee> traineePage = new PageImpl<>(Collections.singletonList(trainee));

        TraineeDto dto = new TraineeDto();
        dto.setId(1L);

        when(traineeRepository.findAll(Pageable.unpaged())).thenReturn(traineePage);
        when(traineeMapper.toDto(trainee)).thenReturn(dto);

        Page<TraineeDto> result = traineeService.findAll(Pageable.unpaged());
        assertEquals(1, result.getContent().size());
    }

    @Test
    void testFindByUsername_found() {
        Trainee trainee = new Trainee();
        trainee.setId(1L);
        TraineeDto dto = new TraineeDto();
        dto.setId(1L);

        when(traineeRepository.findByUserUsername("John.Doe")).thenReturn(Optional.of(trainee));
        when(traineeMapper.toDto(trainee)).thenReturn(dto);

        TraineeDto result = traineeService.findByUsername("John.Doe");
        assertEquals(1L, result.getId());
    }

    @Test
    void testFindByUsername_notFound() {
        when(traineeRepository.findByUserUsername("John.Doe")).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> traineeService.findByUsername("John.Doe"));
    }

    @Test
    void testFindTrainings_returnsMappedDtos() {
        List<Training> trainings = List.of(new Training(), new Training());
        when(traineeRepository.findTrainings(any(), any(), any(), any(), any())).thenReturn(trainings);

        when(trainingMapper.toDto(any(Training.class))).thenReturn(new TrainingDto());

        TrainingsRequest trainingsRequest = new TrainingsRequest();
        trainingsRequest.setUsername("John.Doe");
        trainingsRequest.setStartDate(null);
        trainingsRequest.setEndDate(null);
        trainingsRequest.setTraineeOrTrainerUsername(null);
        trainingsRequest.setTrainingTypeName(null);

        List<TrainingDto> result = traineeService.findTrainings(trainingsRequest);
        assertEquals(2, result.size());
    }

    @Test
    void testFindUnassignedTrainers_returnsMappedDtos() {
        Trainer trainer = new Trainer();
        trainer.setId(1L);
        List<Trainer> trainers = List.of(trainer);

        when(traineeRepository.findByUserUsername("John.Doe")).thenReturn(Optional.of(new Trainee()));
        when(traineeRepository.findUnassignedTrainers("John.Doe")).thenReturn(trainers);
        when(trainerMapper.toDto(any(Trainer.class))).thenReturn(new TrainerDto());

        List<TrainerDto> result = traineeService.findUnassignedTrainers("John.Doe");
        assertEquals(1, result.size());
    }

    @Test
    void testToggleActive_success() {
        Trainee trainee = new Trainee();
        User user = new User();
        user.setActive(true);
        trainee.setUser(user);

        when(traineeRepository.findById(1L)).thenReturn(Optional.of(trainee));
        when(traineeRepository.save(any())).thenReturn(trainee);
        when(traineeMapper.toDto(trainee)).thenReturn(new TraineeDto());

        TraineeDto result = traineeService.toggleActive(1L);
        assertNotNull(result);
        assertFalse(trainee.getUser().isActive());

        result = traineeService.toggleActive(1L);
        assertNotNull(result);
        assertTrue(trainee.getUser().isActive());
    }

    @Test
    void testToggleActive_notFound() {
        when(traineeRepository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> traineeService.toggleActive(999L));
    }

    @Test
    void testToggleActive_byUsername_success() {
        Trainee trainee = new Trainee();
        User user = new User();
        user.setActive(true);
        trainee.setUser(user);

        when(traineeRepository.findByUserUsername("John.Doe")).thenReturn(Optional.of(trainee));
        when(traineeRepository.save(any())).thenReturn(trainee);
        when(traineeMapper.toDto(trainee)).thenReturn(new TraineeDto());

        TraineeDto result = traineeService.toggleActive("John.Doe");
        assertNotNull(result);
        assertFalse(trainee.getUser().isActive());

        result = traineeService.toggleActive("John.Doe");
        assertNotNull(result);
        assertTrue(trainee.getUser().isActive());
    }

    @Test
    void testToggleActive_byUsername_notFound() {
        when(traineeRepository.findByUserUsername("notfound")).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> traineeService.toggleActive("notfound"));
    }

    @Test
    void testUpdateTrainers_replaceWithNewSet() {
        String username = "John.Doe";
        Trainee trainee = new Trainee();
        trainee.setUser(new User());
        trainee.getUser().setUsername(username);

        Trainer oldTrainer = new Trainer();
        oldTrainer.setId(100L);
        trainee.setTrainers(new HashSet<>(List.of(oldTrainer)));

        Set<Long> newIds = Set.of(1L, 2L);
        Trainer t1 = new Trainer(); t1.setId(1L);
        Trainer t2 = new Trainer(); t2.setId(2L);

        when(traineeRepository.findByUserUsername(username)).thenReturn(Optional.of(trainee));
        when(trainerRepository.findAllById(newIds)).thenReturn(List.of(t1, t2));
        when(traineeRepository.save(any(Trainee.class))).thenAnswer(inv -> inv.getArgument(0));
        TraineeDto mapped = new TraineeDto(); mapped.setUsername(username);
        when(traineeMapper.toDto(any(Trainee.class))).thenReturn(mapped);

        TraineeDto result = traineeService.updateTrainers(username, newIds);

        assertNotNull(result);
        assertEquals(username, result.getUsername());
        assertEquals(2, trainee.getTrainers().size());
        assertTrue(trainee.getTrainers().stream().map(Trainer::getId).collect(Collectors.toSet())
                .containsAll(newIds));

        verify(traineeRepository).findByUserUsername(username);
        verify(trainerRepository).findAllById(newIds);
        verify(traineeRepository).save(trainee);
        verify(traineeMapper).toDto(trainee);
    }

    @Test
    void testUpdateTrainers_clearWhenNull() {
        String username = "John.Doe";
        Trainee trainee = new Trainee();
        trainee.setUser(new User());
        trainee.getUser().setUsername(username);

        Trainer existing = new Trainer();
        existing.setId(7L);
        trainee.setTrainers(new HashSet<>(List.of(existing)));

        when(traineeRepository.findByUserUsername(username)).thenReturn(Optional.of(trainee));
        when(traineeRepository.save(any(Trainee.class))).thenAnswer(inv -> inv.getArgument(0));
        when(traineeMapper.toDto(any(Trainee.class))).thenReturn(new TraineeDto());

        TraineeDto result = traineeService.updateTrainers(username, null);

        assertNotNull(result);
        assertTrue(trainee.getTrainers().isEmpty());
        verify(trainerRepository, never()).findAllById(any());
        verify(traineeRepository).save(trainee);
    }

    @Test
    void testUpdateTrainers_clearWhenEmptySet() {
        String username = "John.Doe";
        Trainee trainee = new Trainee();
        trainee.setUser(new User());
        trainee.getUser().setUsername(username);
        Trainer existing = new Trainer();
        existing.setId(9L);
        trainee.setTrainers(new HashSet<>(List.of(existing)));

        when(traineeRepository.findByUserUsername(username)).thenReturn(Optional.of(trainee));
        when(traineeRepository.save(any(Trainee.class))).thenAnswer(inv -> inv.getArgument(0));
        when(traineeMapper.toDto(any(Trainee.class))).thenReturn(new TraineeDto());

        TraineeDto result = traineeService.updateTrainers(username, Collections.emptySet());

        assertNotNull(result);
        assertTrue(trainee.getTrainers().isEmpty());
        verify(trainerRepository, never()).findAllById(any());
        verify(traineeRepository).save(trainee);
    }

    @Test
    void testUpdateTrainers_traineeNotFound_throws() {
        when(traineeRepository.findByUserUsername("absent")).thenReturn(Optional.empty());
        assertThrows(NoSuchElementException.class,
                () -> traineeService.updateTrainers("absent", Set.of(1L, 2L)));
        verify(trainerRepository, never()).findAllById(any());
        verify(traineeRepository, never()).save(any());
    }

    @Test
    void testUpdate_success() {
        TraineeDto dto = new TraineeDto();
        dto.setId(1L);
        dto.setAddress("New Address");

        Trainee entity = new Trainee();
        User user = new User();
        user.setUsername("John.Doe");
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setPassword("password12");
        user.setActive(true);

        entity.setUser(user);
        entity.setAddress("New Address");

        Trainee updated = new Trainee();
        user = new User();
        user.setUsername("John.Doe");
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setPassword("password12");
        user.setActive(true);

        entity.setUser(user);
        updated.setAddress("New Address");

        TraineeDto resultDto = new TraineeDto();
        resultDto.setAddress("New Address");

        when(traineeMapper.toEntity(dto)).thenReturn(entity);
        when(traineeRepository.save(entity)).thenReturn(updated);
        when(traineeMapper.toDto(updated)).thenReturn(resultDto);

        TraineeDto result = traineeService.update(1L, dto);
        assertEquals("New Address", result.getAddress());
    }

    @Test
    void testUpdate_shouldUpdateFieldsCorrectly() {
        String username = "john.doe";

        Trainee existingTrainee = new Trainee();
        User user = new User();
        existingTrainee.setId(1L);
        user.setUsername(username);
        user.setFirstName("OldFirst");
        user.setLastName("OldLast");
        existingTrainee.setDateOfBirth(LocalDate.of(1990, 1, 1));
        existingTrainee.setAddress("Old Address");
        user.setActive(true);

        existingTrainee.setUser(user);

        TraineeDto mappedDto = new TraineeDto();
        mappedDto.setId(1L);
        mappedDto.setUsername(username);
        mappedDto.setFirstName("OldFirst");
        mappedDto.setLastName("OldLast");
        mappedDto.setDateOfBirth(LocalDate.of(1990, 1, 1));
        mappedDto.setAddress("Old Address");
        mappedDto.setActive(true);

        TraineeUpdateRequest updateRequest = new TraineeUpdateRequest();
        updateRequest.setUsername(username);
        updateRequest.setFirstName("NewFirst");
        updateRequest.setLastName("NewLast");
        updateRequest.setDateOfBirth(LocalDate.of(2000, 5, 15));
        updateRequest.setAddress("New Address");
        updateRequest.setActive(false);

        when(traineeRepository.findByUserUsername(username)).thenReturn(Optional.of(existingTrainee));
        when(traineeMapper.toDto(existingTrainee)).thenReturn(mappedDto);
        when(traineeMapper.toEntity(any(TraineeDto.class))).thenReturn(existingTrainee);
        when(traineeRepository.save(any(Trainee.class))).thenReturn(existingTrainee);

        doNothing().when(credentialsProvider).provideUsernameToUser(any(), any());

        TraineeDto result = traineeService.update(username, updateRequest);

        assertEquals("NewFirst", result.getFirstName());
        assertEquals("NewLast", result.getLastName());
        assertEquals(LocalDate.of(2000, 5, 15), result.getDateOfBirth());
        assertEquals("New Address", result.getAddress());
        assertFalse(result.isActive());
    }

    @Test
    void testDelete_success() {
        traineeService.delete(1L);
        verify(traineeRepository).deleteById(1L);
    }
}

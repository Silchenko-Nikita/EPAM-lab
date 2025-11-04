package com.epam.service.impl.mapper;

import com.epam.module.dto.TrainerDto;
import com.epam.module.entity.Trainee;
import com.epam.module.entity.Trainer;
import com.epam.module.entity.TrainingType;
import com.epam.module.entity.User;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TrainerMapperTest {

    private final TrainerMapper mapper = Mappers.getMapper(TrainerMapper.class);

    @Test
    void testToDto() {
        Trainer entity = new Trainer();
        entity.setId(1L);
        TrainingType trainingType = new TrainingType();
        trainingType.setId(2L);
        trainingType.setName("s1");
        entity.setSpecialization(trainingType);

        User user = new User();
        user.setId(1L);
        user.setUsername("John.Doe");
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setPassword("password12");
        user.setActive(true);
        entity.setUser(user);

        TrainerDto dto = mapper.toDto(entity);

        assertEquals(entity.getId(), dto.getId());
        assertEquals(entity.getUser().getId(), dto.getUserId());
        assertEquals(entity.getUser().getFirstName(), dto.getFirstName());
        assertEquals(entity.getUser().getLastName(), dto.getLastName());
        assertEquals(entity.getUser().getUsername(), dto.getUsername());
        assertEquals(entity.getUser().getPassword(), dto.getPassword());
        assertEquals(entity.getUser().isActive(), dto.isActive());
        assertEquals(entity.getSpecialization().getId(), dto.getSpecialization());
    }

    @Test
    void testToDto_nullUserFields_success() {
        Trainer entity = new Trainer();
        entity.setId(1L);
        TrainingType trainingType = new TrainingType();
        trainingType.setId(2L);
        trainingType.setName("s1");
        entity.setSpecialization(trainingType);

        User user = new User();
        entity.setUser(user);

        TrainerDto dto = mapper.toDto(entity);

        assertEquals(entity.getId(), dto.getId());
        assertNull(dto.getUserId());
        assertNull(dto.getFirstName());
        assertNull(dto.getLastName());
        assertNull(dto.getUsername());
        assertNull(dto.getPassword());
        assertFalse(dto.isActive());
        assertEquals(entity.getSpecialization().getId(), dto.getSpecialization());
    }

    @Test
    void testToDto_nullSpecializationId_success() {
        Trainer entity = new Trainer();
        entity.setId(1L);
        TrainingType trainingType = new TrainingType();
        trainingType.setName("s1");
        entity.setSpecialization(trainingType);

        User user = new User();
        user.setId(1L);
        user.setUsername("John.Doe");
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setPassword("password12");
        user.setActive(true);
        entity.setUser(user);

        TrainerDto dto = mapper.toDto(entity);

        assertEquals(entity.getId(), dto.getId());
        assertEquals(entity.getUser().getId(), dto.getUserId());
        assertEquals(entity.getUser().getFirstName(), dto.getFirstName());
        assertEquals(entity.getUser().getLastName(), dto.getLastName());
        assertEquals(entity.getUser().getUsername(), dto.getUsername());
        assertEquals(entity.getUser().getPassword(), dto.getPassword());
        assertEquals(entity.getUser().isActive(), dto.isActive());
        assertNull(dto.getSpecialization());
    }

    @Test
    void testToDto_nullSpecialization_success() {
        Trainer entity = new Trainer();
        entity.setId(1L);
        entity.setSpecialization(null);

        User user = new User();
        user.setId(1L);
        user.setUsername("John.Doe");
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setPassword("password12");
        user.setActive(true);
        entity.setUser(user);

        TrainerDto dto = mapper.toDto(entity);

        assertEquals(entity.getId(), dto.getId());
        assertEquals(entity.getUser().getId(), dto.getUserId());
        assertEquals(entity.getUser().getFirstName(), dto.getFirstName());
        assertEquals(entity.getUser().getLastName(), dto.getLastName());
        assertEquals(entity.getUser().getUsername(), dto.getUsername());
        assertEquals(entity.getUser().getPassword(), dto.getPassword());
        assertEquals(entity.getUser().isActive(), dto.isActive());
        assertNull(dto.getSpecialization());
    }

    @Test
    void testToDto_nullUser_success() {
        Trainer entity = new Trainer();
        entity.setId(1L);
        TrainingType trainingType = new TrainingType();
        trainingType.setId(2L);
        trainingType.setName("s1");
        entity.setSpecialization(trainingType);

        TrainerDto dto = mapper.toDto(entity);

        assertEquals(entity.getId(), dto.getId());
        assertNull(dto.getUserId());
        assertNull(dto.getFirstName());
        assertNull(dto.getLastName());
        assertNull(dto.getUsername());
        assertNull(dto.getPassword());
        assertFalse(dto.isActive());
        assertEquals(entity.getSpecialization().getId(), dto.getSpecialization());
    }


    @Test
    void testToEntity() {
        TrainerDto dto = new TrainerDto();
        dto.setId(2L);
        dto.setFirstName("Jane");
        dto.setLastName("Smith");
        dto.setUsername("Jane.Smith");
        dto.setPassword("topsecret");
        dto.setActive(false);
        TrainingType trainingType = new TrainingType();
        trainingType.setId(2L);
        trainingType.setName("Yoga");
        dto.setSpecialization(trainingType.getId());

        Trainer entity = mapper.toEntity(dto);

        assertEquals(dto.getId(), entity.getId());
        assertEquals(dto.getUserId(), entity.getUser().getId());
        assertEquals(dto.getFirstName(), entity.getUser().getFirstName());
        assertEquals(dto.getLastName(), entity.getUser().getLastName());
        assertEquals(dto.getUsername(), entity.getUser().getUsername());
        assertEquals(dto.getPassword(), entity.getUser().getPassword());
        assertEquals(dto.isActive(), entity.getUser().isActive());
        assertEquals(dto.getSpecialization(), entity.getSpecialization().getId());
    }

    @Test
    void testMapTraineeIds_withTrainees() {
        Trainee t1 = new Trainee();
        t1.setId(10L);
        Trainee t2 = new Trainee();
        t2.setId(20L);

        Set<Trainee> trainees = new HashSet<>();
        trainees.add(t1);
        trainees.add(t2);

        Set<Long> result = mapper.mapTraineeIds(trainees);
        assertTrue(result.contains(10L));
        assertTrue(result.contains(20L));
        assertEquals(2, result.size());
    }

    @Test
    void testMapTraineeIds_withNull() {
        assertNull(mapper.mapTraineeIds(null));
    }

    @Test
    void testMapToTrainees_withIds() {
        Set<Long> ids = Set.of(100L, 200L);
        Set<Trainee> trainees = mapper.mapToTrainees(ids);

        assertNotNull(trainees);
        assertEquals(2, trainees.size());
        assertTrue(trainees.stream().anyMatch(t -> t.getId() == 100L));
        assertTrue(trainees.stream().anyMatch(t -> t.getId() == 200L));
    }

    @Test
    void testMapToTrainees_withNull() {
        assertNull(mapper.mapToTrainees(null));
    }

    @Test
    void testMapToUser_withDto() {
        TrainerDto dto = new TrainerDto();
        dto.setUserId(1L);
        dto.setFirstName("Alex");
        dto.setLastName("Stone");
        dto.setUsername("Alex.Stone");
        dto.setPassword("password12");
        dto.setActive(true);

        User user = mapper.mapToUser(dto);
        assertEquals(dto.getUserId(), user.getId());
        assertEquals(dto.getFirstName(), user.getFirstName());
        assertEquals(dto.getLastName(), user.getLastName());
        assertEquals(dto.getUsername(), user.getUsername());
        assertEquals(dto.getPassword(), user.getPassword());
        assertTrue(user.isActive());
    }

    @Test
    void testMapToUser_withNull() {
        assertNull(mapper.mapToUser(null));
    }

    @Test
    void testToDto_nullInput() {
        assertNull(mapper.toDto(null));
    }

    @Test
    void testToEntity_nullInput() {
        assertNull(mapper.toEntity(null));
    }
}

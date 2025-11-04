package com.epam.service.impl.mapper;

import com.epam.module.dto.TraineeDto;
import com.epam.module.dto.TrainerDto;
import com.epam.module.entity.Trainee;
import com.epam.module.entity.Trainer;
import com.epam.module.entity.User;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class TraineeMapperTest {

    private final TraineeMapper mapper = Mappers.getMapper(TraineeMapper.class);

    @Test
    void testToDto() {
        Trainee entity = new Trainee();
        entity.setId(1L);
        User user = new User();
        user.setId(1L);
        user.setUsername("John.Doe");
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setPassword("password12");
        user.setActive(true);
        entity.setUser(user);

        entity.setAddress("123 Main St");
        entity.setDateOfBirth(LocalDate.of(2000, 1, 1));

        TraineeDto dto = mapper.toDto(entity);

        assertEquals(entity.getId(), dto.getId());
        assertEquals(entity.getUser().getId(), dto.getUserId());
        assertEquals(entity.getUser().getFirstName(), dto.getFirstName());
        assertEquals(entity.getUser().getLastName(), dto.getLastName());
        assertEquals(entity.getUser().getUsername(), dto.getUsername());
        assertEquals(entity.getUser().getPassword(), dto.getPassword());
        assertEquals(entity.getUser().isActive(), dto.isActive());
        assertEquals(entity.getAddress(), dto.getAddress());
        assertEquals(entity.getDateOfBirth(), dto.getDateOfBirth());
    }

    @Test
    void testToDto_nullUserFields_success() {
        Trainee entity = new Trainee();
        User user = new User();
        entity.setUser(user);
        entity.setId(1L);
        entity.setAddress("123 Main St");
        entity.setDateOfBirth(LocalDate.of(2000, 1, 1));

        TraineeDto dto = mapper.toDto(entity);

        assertEquals(entity.getId(), dto.getId());
        assertNull(dto.getUserId());
        assertNull(dto.getFirstName());
        assertNull(dto.getLastName());
        assertNull(dto.getUsername());
        assertNull(dto.getPassword());
        assertFalse(dto.isActive());
        assertEquals(entity.getAddress(), dto.getAddress());
        assertEquals(entity.getDateOfBirth(), dto.getDateOfBirth());
    }

    @Test
    void testToDto_nullUser_success() {
        Trainee entity = new Trainee();
        entity.setId(1L);
        entity.setAddress("123 Main St");
        entity.setDateOfBirth(LocalDate.of(2000, 1, 1));

        TraineeDto dto = mapper.toDto(entity);

        assertEquals(entity.getId(), dto.getId());
        assertNull(dto.getUserId());
        assertNull(dto.getFirstName());
        assertNull(dto.getLastName());
        assertNull(dto.getUsername());
        assertNull(dto.getPassword());
        assertFalse(dto.isActive());
        assertEquals(entity.getAddress(), dto.getAddress());
        assertEquals(entity.getDateOfBirth(), dto.getDateOfBirth());
    }

    @Test
    void testToEntity() {
        TraineeDto dto = new TraineeDto();
        dto.setId(2L);
        dto.setFirstName("Jane");
        dto.setLastName("Smith");
        dto.setUsername("Jane.Smith");
        dto.setPassword("topsecret");
        dto.setActive(false);
        dto.setAddress("456 Market St");
        dto.setDateOfBirth(LocalDate.of(1995, 5, 5));

        Trainee entity = mapper.toEntity(dto);

        assertEquals(dto.getId(), entity.getId());
        assertEquals(dto.getFirstName(), entity.getUser().getFirstName());
        assertEquals(dto.getLastName(), entity.getUser().getLastName());
        assertEquals(dto.getUsername(), entity.getUser().getUsername());
        assertEquals(dto.getPassword(), entity.getUser().getPassword());
        assertEquals(dto.isActive(), entity.getUser().isActive());
        assertEquals(dto.getAddress(), entity.getAddress());
        assertEquals(dto.getDateOfBirth(), entity.getDateOfBirth());
    }

    @Test
    void testMapTrainerIds_withTrainers() {
        Trainer t1 = new Trainer();
        t1.setId(10L);
        Trainer t2 = new Trainer();
        t2.setId(20L);

        Set<Trainer> trainers = new HashSet<>();
        trainers.add(t1);
        trainers.add(t2);

        Set<Long> result = mapper.mapTrainerIds(trainers);
        assertTrue(result.contains(10L));
        assertTrue(result.contains(20L));
        assertEquals(2, result.size());
    }

    @Test
    void testMapTrainerIds_withNull() {
        assertNull(mapper.mapTrainerIds(null));
    }

    @Test
    void testMapToTrainers_withIds() {
        Set<Long> ids = Set.of(100L, 200L);
        Set<Trainer> trainers = mapper.mapToTrainers(ids);

        assertNotNull(trainers);
        assertEquals(2, trainers.size());
        assertTrue(trainers.stream().anyMatch(t -> t.getId() == 100L));
        assertTrue(trainers.stream().anyMatch(t -> t.getId() == 200L));
    }

    @Test
    void testMapToTrainers_withNull() {
        assertNull(mapper.mapToTrainers(null));
    }

    @Test
    void testMapToUser_withDto() {
        TraineeDto dto = new TraineeDto();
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

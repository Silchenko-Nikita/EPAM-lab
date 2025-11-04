package com.epam.service.impl.mapper;

import com.epam.module.dto.*;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class TrainerRestMapperTest {

    private final TrainerRestMapper mapper = Mappers.getMapper(TrainerRestMapper.class);

    @Test
    void toGetTrainerResponse_shouldMapFieldsCorrectly() {
        TrainerDto dto = new TrainerDto();
        dto.setFirstName("John");
        dto.setLastName("Doe");
        dto.setActive(true);

        GetTrainerResponse response = mapper.toGetTrainerResponse(dto);

        assertEquals("John", response.getFirstName());
        assertEquals("Doe", response.getLastName());
        assertTrue(response.isActive());
    }

    @Test
    void toTrainerUpdateResponse_shouldMapFieldsCorrectly() {
        TrainerDto dto = new TrainerDto();
        dto.setUsername("Alice.Smith");
        dto.setFirstName("Alice");
        dto.setLastName("Smith");
        dto.setActive(false);

        TrainerUpdateResponse response = mapper.toTrainerUpdateResponse(dto);

        assertEquals("Alice.Smith", response.getUsername());
        assertEquals("Alice", response.getFirstName());
        assertEquals("Smith", response.getLastName());
        assertFalse(response.isActive());
    }

    @Test
    void toGetTrainerTrainingResponse_shouldMapFieldsCorrectly() {
        TrainingDto dto = new TrainingDto();
        dto.setName("Crossfit");
        dto.setStartDate(LocalDateTime.of(2025, 10, 5, 14, 0));
        dto.setDuration(90);

        GetTrainerTrainingResponse response = mapper.toGetTrainerTrainingResponse(dto);

        assertEquals("Crossfit", response.getName());
        assertEquals(LocalDateTime.of(2025, 10, 5, 14, 0), response.getStartDate());
        assertEquals(90, response.getDuration());
    }

    @Test
    void toTrainerDto_shouldIgnoreSpecialization() {
        TrainerCreateRequest request = new TrainerCreateRequest();
        request.setFirstName("Bob");
        request.setLastName("Brown");
        request.setSpecialization("Strength");

        TrainerDto dto = mapper.toTrainerDto(request);

        assertEquals("Bob", dto.getFirstName());
        assertEquals("Brown", dto.getLastName());
        assertNull(dto.getSpecialization(), "Specialization should be ignored and set to null");
    }

    @Test
    void toGetTrainerResponse_nullInput() {
        assertNull(mapper.toGetTrainerResponse(null));
    }

    @Test
    void toTrainerUpdateResponse_nullInput() {
        assertNull(mapper.toTrainerUpdateResponse(null));
    }

    @Test
    void toGetTrainerTrainingResponse_nullInput() {
        assertNull(mapper.toGetTrainerTrainingResponse(null));
    }

    @Test
    void toTrainerDto_nullInput() {
        assertNull(mapper.toTrainerDto(null));
    }
}

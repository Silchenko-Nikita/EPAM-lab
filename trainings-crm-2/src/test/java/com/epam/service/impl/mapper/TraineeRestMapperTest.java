package com.epam.service.impl.mapper;

import com.epam.module.dto.*;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class TraineeRestMapperTest {

    private final TraineeRestMapper mapper = Mappers.getMapper(TraineeRestMapper.class);

    @Test
    void toGetTraineeResponse_shouldMapFieldsCorrectly() {
        TraineeDto dto = new TraineeDto();
        dto.setFirstName("John");
        dto.setLastName("Doe");
        dto.setDateOfBirth(LocalDate.of(1995, 1, 1));
        dto.setAddress("123 Street");
        dto.setActive(true);

        GetTraineeResponse response = mapper.toGetTraineeResponse(dto);

        assertEquals("John", response.getFirstName());
        assertEquals("Doe", response.getLastName());
        assertEquals(LocalDate.of(1995, 1, 1), response.getDateOfBirth());
        assertEquals("123 Street", response.getAddress());
        assertTrue(response.isActive());
    }

    @Test
    void toTraineeUpdateResponse_shouldMapFieldsCorrectly() {
        TraineeDto dto = new TraineeDto();
        dto.setUsername("Jane.Smith");
        dto.setFirstName("Jane");
        dto.setLastName("Smith");
        dto.setDateOfBirth(LocalDate.of(1990, 5, 15));
        dto.setAddress("456 Avenue");
        dto.setActive(false);

        TraineeUpdateResponse response = mapper.toTraineeUpdateResponse(dto);

        assertEquals("Jane.Smith", response.getUsername());
        assertEquals("Jane", response.getFirstName());
        assertEquals("Smith", response.getLastName());
        assertEquals(LocalDate.of(1990, 5, 15), response.getDateOfBirth());
        assertEquals("456 Avenue", response.getAddress());
        assertFalse(response.isActive());
    }

    @Test
    void toGetTraineeTrainingResponse_shouldMapFieldsCorrectly() {
        TrainingDto dto = new TrainingDto();
        dto.setName("Yoga");
        dto.setStartDate(LocalDateTime.of(2025, 8, 10, 9, 0));
        dto.setDuration(60);

        GetTraineeTrainingResponse response = mapper.toGetTraineeTrainingResponse(dto);

        assertEquals("Yoga", response.getName());
        assertEquals(LocalDateTime.of(2025, 8, 10, 9, 0), response.getStartDate());
        assertEquals(60, response.getDuration());
    }

    @Test
    void toTraineeDto_shouldMapFromCreateRequestCorrectly() {
        TraineeCreateRequest request = new TraineeCreateRequest();
        request.setFirstName("Alice");
        request.setLastName("Brown");
        request.setDateOfBirth(LocalDate.of(1999, 12, 31));
        request.setAddress("789 Road");

        TraineeDto dto = mapper.toTraineeDto(request);

        assertEquals("Alice", dto.getFirstName());
        assertEquals("Brown", dto.getLastName());
        assertEquals(LocalDate.of(1999, 12, 31), dto.getDateOfBirth());
        assertEquals("789 Road", dto.getAddress());
    }

    @Test
    void toGetTraineeResponse_nullInput() {
        assertNull(mapper.toGetTraineeResponse(null));
    }

    @Test
    void toTraineeUpdateResponse_nullInput() {
        assertNull(mapper.toTraineeUpdateResponse(null));
    }

    @Test
    void toGetTraineeTrainingResponse_nullInput() {
        assertNull(mapper.toGetTraineeTrainingResponse(null));
    }

    @Test
    void toTraineeDto_nullInput() {
        assertNull(mapper.toTraineeDto(null));
    }
}

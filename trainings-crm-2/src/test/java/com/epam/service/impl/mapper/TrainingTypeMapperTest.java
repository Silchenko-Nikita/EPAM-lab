package com.epam.service.impl.mapper;

import com.epam.module.dto.TrainingTypeDto;
import com.epam.module.entity.TrainingType;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class TrainingTypeMapperTest {

    private final TrainingTypeMapper mapper = Mappers.getMapper(TrainingTypeMapper.class);

    @Test
    void toDto_shouldMapAllFieldsCorrectly() {
        TrainingType entity = new TrainingType();
        entity.setId(1L);
        entity.setName("Cardio");
        entity.setTrainings(Set.of());

        TrainingTypeDto dto = mapper.toDto(entity);

        assertNotNull(dto);
        assertEquals(1L, dto.getId());
        assertEquals("Cardio", dto.getName());
    }

    @Test
    void toEntity_shouldMapAllFieldsCorrectly() {
        TrainingTypeDto dto = new TrainingTypeDto();
        dto.setId(2L);
        dto.setName("Strength");

        TrainingType entity = mapper.toEntity(dto);

        assertNotNull(entity);
        assertEquals(2L, entity.getId());
        assertEquals("Strength", entity.getName());
        assertNotNull(entity.getTrainings());
    }
}

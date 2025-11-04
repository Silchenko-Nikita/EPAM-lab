package com.epam.service.impl;

import com.epam.module.dto.TrainingTypeDto;
import com.epam.module.entity.TrainingType;
import com.epam.service.impl.mapper.TrainingTypeMapper;
import com.epam.storage.TrainingTypeRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrainingTypeServiceImplTest {

    @Mock
    private TrainingTypeRepository trainingTypeRepository;

    @Mock
    private TrainingTypeMapper trainingTypeMapper;

    @InjectMocks
    private TrainingTypeServiceImpl trainingTypeService;

    @Test
    void find_shouldReturnDto_whenTrainingTypeExists() {
        TrainingType entity = new TrainingType();
        entity.setId(1L);
        entity.setName("Cardio");

        TrainingTypeDto dto = new TrainingTypeDto();
        dto.setId(1L);
        dto.setName("Cardio");

        when(trainingTypeRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(trainingTypeMapper.toDto(entity)).thenReturn(dto);

        TrainingTypeDto result = trainingTypeService.find(1L);

        assertEquals("Cardio", result.getName());
        verify(trainingTypeRepository).findById(1L);
        verify(trainingTypeMapper).toDto(entity);
    }

    @Test
    void find_shouldThrow_whenNotFound() {
        when(trainingTypeRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> trainingTypeService.find(1L));
    }

    @Test
    void findByName_shouldReturnDto_whenExists() {
        TrainingType entity = new TrainingType();
        entity.setId(2L);
        entity.setName("Strength");

        TrainingTypeDto dto = new TrainingTypeDto();
        dto.setId(2L);
        dto.setName("Strength");

        when(trainingTypeRepository.findByName("Strength")).thenReturn(Optional.of(entity));
        when(trainingTypeMapper.toDto(entity)).thenReturn(dto);

        TrainingTypeDto result = trainingTypeService.findByName("Strength");

        assertEquals("Strength", result.getName());
    }

    @Test
    void findByName_shouldThrow_whenNotFound() {
        when(trainingTypeRepository.findByName("Unknown")).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> trainingTypeService.findByName("Unknown"));
    }

    @Test
    void findAll_shouldReturnPageOfDtos() {
        TrainingType entity = new TrainingType();
        entity.setId(1L);
        entity.setName("Yoga");

        TrainingTypeDto dto = new TrainingTypeDto();
        dto.setId(1L);
        dto.setName("Yoga");

        Pageable pageable = PageRequest.of(0, 10);
        Page<TrainingType> entityPage = new PageImpl<>(List.of(entity));
        Page<TrainingTypeDto> dtoPage = new PageImpl<>(List.of(dto));

        when(trainingTypeRepository.findAll(pageable)).thenReturn(entityPage);
        when(trainingTypeMapper.toDto(entity)).thenReturn(dto);

        Page<TrainingTypeDto> result = trainingTypeService.findAll(pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals("Yoga", result.getContent().get(0).getName());
    }
}

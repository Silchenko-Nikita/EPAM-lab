package com.epam.service.impl;

import com.epam.module.dto.TrainingTypeDto;
import com.epam.service.TrainingTypeService;
import com.epam.service.impl.mapper.TrainingTypeMapper;
import com.epam.storage.TrainingTypeRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Log4j2
@Service
@RequiredArgsConstructor
@Transactional
public class TrainingTypeServiceImpl implements TrainingTypeService {
    private final TrainingTypeRepository trainingTypeRepository;
    private final TrainingTypeMapper trainingTypeMapper;

    @Override
    public TrainingTypeDto find(Long id) {
        return trainingTypeRepository.findById(id)
                .map(trainingTypeMapper::toDto)
                .orElseThrow(() -> new EntityNotFoundException("TrainingType with id " + id + " not found"));
    }

    @Override
    public TrainingTypeDto findByName(String name) {
        return trainingTypeRepository.findByName(name)
                .map(trainingTypeMapper::toDto)
                .orElseThrow(() -> new EntityNotFoundException("TrainingType with name " + name + " not found"));
    }

    @Override
    public Page<TrainingTypeDto> findAll(Pageable pageable) {
        return trainingTypeRepository.findAll(pageable)
                .map(trainingTypeMapper::toDto);
    }
}

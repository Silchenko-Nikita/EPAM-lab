package com.epam.service;

import com.epam.module.dto.TraineeDto;
import com.epam.module.dto.TrainingTypeDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Service interface for managing {@link com.epam.module.dto.TrainingTypeDto} entities.
 */
public interface TrainingTypeService {

    /**
     * Finds a training type by their unique Id.
     *
     * @param id the unique ID of the training type
     * @return the {@link TrainingTypeDto} associated with the given ID
     * @throws java.util.NoSuchElementException if no training type is found with the given ID
     */
    TrainingTypeDto find(Long id);

    /**
     * Finds a TrainingType by their unique Name.
     *
     * @param name the unique Name of the trainee
     * @return the {@link TrainingTypeDto} associated with the Name
     * @throws java.util.NoSuchElementException if no trainingType is found with the given Name
     */
    TrainingTypeDto findByName(String name);

    /**
     * Retrieves a paginated list of all training types.
     *
     * @param pageable the {@link Pageable} object for pagination configuration
     * @return a {@link Page} of {@link TraineeDto} objects
     */
    Page<TrainingTypeDto> findAll(Pageable pageable);
}

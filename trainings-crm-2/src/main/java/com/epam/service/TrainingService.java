package com.epam.service;

import com.epam.module.dto.TrainingCreateRequest;
import com.epam.module.dto.TrainingDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Service interface for managing {@link com.epam.module.dto.TrainingDto} entities.
 */
public interface TrainingService {
    /**
     * Creates a new training based on the provided TrainingCreateRequest.
     *
     * @param trainingCreateRequest the {@link TrainingCreateRequest} containing the training data to create
     * @return the created {@link TrainingCreateRequest} or null if there is trainings overlap
     */
    TrainingDto create(TrainingCreateRequest trainingCreateRequest);

    /**
     * Creates a new training based on the provided DTO.
     *
     * @param element the {@link TrainingDto} containing the training data to create
     * @return the created {@link TrainingDto} or null if there is trainings overlap
     */
    TrainingDto create(TrainingDto element);

    /**
     * Finds a training by their unique Id.
     *
     * @param id the unique ID of the training
     * @return the {@link TrainingDto} associated with the given ID
     * @throws java.util.NoSuchElementException if no training is found with the given ID
     */
    TrainingDto find(Long id);

    /**
     * Retrieves a paginated list of all trainings.
     *
     * @param pageable the {@link Pageable} object for pagination configuration
     * @return a {@link Page} of {@link TrainingDto} objects
     */
    Page<TrainingDto> findAll(Pageable pageable);

    /**
     * Updates an existing training's data.
     *
     * @param id the ID of the training to update
     * @param element the updated {@link TrainingDto} data
     * @return the updated {@link TrainingDto}
     * @throws java.util.NoSuchElementException if no training is found with the given ID
     */
    TrainingDto update(Long id, TrainingDto element);

    /**
     * Deletes a training by their unique ID.
     *
     * @param id the ID of the training to delete
     */
    void delete(Long id);

    /**
     * Deletes a training by their name.
     *
     * @param name the name of the training to delete
     */
    void delete(String name);
}

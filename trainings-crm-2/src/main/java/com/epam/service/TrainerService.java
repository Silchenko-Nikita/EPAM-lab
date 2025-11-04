package com.epam.service;

import com.epam.module.dto.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Service interface for managing {@link com.epam.module.dto.TrainerDto} entities.
 */
public interface TrainerService {

    /**
     * Creates a new trainer based on the provided DTO.
     *
     * @param element the {@link TrainerDto} containing the trainer data to create
     * @return the created {@link TrainerDto} with generated credentials
     */
    TrainerDto create(TrainerDto element);

    /**
     * Finds a trainer by their unique Id.
     *
     * @param id the unique ID of the trainer
     * @return the {@link TrainerDto} associated with the given ID
     * @throws java.util.NoSuchElementException if no trainer is found with the given ID
     */
    TrainerDto find(Long id);

    /**
     * Finds a trainer by their unique Username.
     *
     * @param username the unique Username of the trainer
     * @return the {@link TrainerDto} associated with the Username ID
     * @throws java.util.NoSuchElementException if no trainer is found with the given Username
     */
    TrainerDto findByUsername(String username);

    /**
     * Retrieves a paginated list of all trainers.
     *
     * @param pageable the {@link Pageable} object for pagination configuration
     * @return a {@link Page} of {@link TrainerDto} objects
     */
    Page<TrainerDto> findAll(Pageable pageable);

    /**
     * Retrieves a list of {@link TrainingDto} for a given trainer based on filter criteria.
     *
     * @param requestDto {@link TrainingsRequest} data to perform filtering
     * @return a list of {@link TrainingDto} matching the given criteria
     */
    List<TrainingDto> findTrainings(TrainingsRequest requestDto);

    /**
     * Updates an existing trainer's data.
     *
     * @param id the ID of the trainer to update
     * @param element the updated {@link TrainerDto} data
     * @return the updated {@link TrainerDto}
     * @throws java.util.NoSuchElementException if no trainer is found with the given ID
     */
    TrainerDto update(Long id, TrainerDto element);

    /**
     * Updates an existing trainer's data.
     *
     * @param username the username of the trainer to update
     * @param updateDto the updated {@link TrainerUpdateRequest} data
     * @return the updated {@link TrainerDto}
     * @throws java.util.NoSuchElementException if no trainer is found with the given username
     */
    TrainerDto update(String username, TrainerUpdateRequest updateDto);

    /**
     * Toggles the active status of a trainer's user account.
     *
     * @param id the ID of the trainer whose active status should be toggled
     * @return the updated {@link TrainerDto} with new active status
     * @throws java.util.NoSuchElementException if no trainer is found with the given ID
     */
    TrainerDto toggleActive(Long id);

    /**
     * Toggles the active status of a trainer's user account.
     *
     * @param username the username of the trainer whose active status should be toggled
     * @return the updated {@link TrainerDto} with new active status
     * @throws java.util.NoSuchElementException if no trainer is found with the given ID
     */
    TrainerDto toggleActive(String username);

    /**
     * Deletes a trainer by their unique ID.
     *
     * @param id the ID of the trainer to delete
     */
    void delete(Long id);
}

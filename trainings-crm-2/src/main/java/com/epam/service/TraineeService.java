package com.epam.service;

import com.epam.module.dto.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Set;

/**
 * Service interface for managing {@link com.epam.module.dto.TraineeDto} entities.
 */
public interface TraineeService {

    /**
     * Creates a new trainee based on the provided DTO.
     *
     * @param element the {@link TraineeDto} containing the trainee data to create
     * @return the created {@link TraineeDto} with generated credentials
     */
    TraineeDto create(TraineeDto element);

    /**
     * Finds a trainee by their unique Id.
     *
     * @param id the unique ID of the trainee
     * @return the {@link TraineeDto} associated with the given ID
     * @throws java.util.NoSuchElementException if no trainee is found with the given ID
     */
    TraineeDto find(Long id);

    /**
     * Finds a trainee by their unique Username.
     *
     * @param username the unique Username of the trainee
     * @return the {@link TraineeDto} associated with the Username ID
     * @throws java.util.NoSuchElementException if no trainee is found with the given Username
     */
    TraineeDto findByUsername(String username);

    /**
     * Retrieves a paginated list of all trainees.
     *
     * @param pageable the {@link Pageable} object for pagination configuration
     * @return a {@link Page} of {@link TraineeDto} objects
     */
    Page<TraineeDto> findAll(Pageable pageable);

    /**
     * Retrieves a list of trainings assigned to a trainee, with optional filters.
     *
     * @param requestDto {@link TrainingsRequest} data to perform filtering
     * @return a list of {@link TrainingDto} matching the provided filters
     */
    List<TrainingDto> findTrainings(TrainingsRequest requestDto);

    /**
     * Retrieves a list of trainers who are not currently assigned to the specified trainee.
     *
     * @param traineeUsername the username of the trainee
     * @return a list of unassigned {@link TrainerDto} entities
     */
    List<TrainerDto> findUnassignedTrainers(String traineeUsername);

    /**
     * Updates an existing trainee's data.
     *
     * @param id the ID of the trainee to update
     * @param element the updated {@link TraineeDto} data
     * @return the updated {@link TraineeDto}
     * @throws java.util.NoSuchElementException if no trainee is found with the given ID
     */
    TraineeDto update(Long id, TraineeDto element);

    /**
     * Updates an existing trainee's data.
     *
     * @param username the username of the trainee to update
     * @param updateDto the updated {@link TraineeUpdateRequest} data
     * @return the updated {@link TraineeDto}
     * @throws java.util.NoSuchElementException if no trainee is found with the given username
     */
    TraineeDto update(String username, TraineeUpdateRequest updateDto);

    /**
     * Toggles the active status of a trainee's user account.
     *
     * @param id the ID of the trainee whose active status should be toggled
     * @return the updated {@link TraineeDto} with new active status
     * @throws java.util.NoSuchElementException if no trainee is found with the given ID
     */
    TraineeDto toggleActive(Long id);

    /**
     * Toggles the active status of a trainee's user account.
     *
     * @param username the username of the trainee whose active status should be toggled
     * @return the updated {@link TraineeDto} with new active status
     * @throws java.util.NoSuchElementException if no trainee is found with the given ID
     */
    TraineeDto toggleActive(String username);

    /**
     * Updates the list of trainers assigned to the specified trainee.
     *
     * @param username the username of the trainee
     * @param newTrainerIds the set of trainer IDs to assign
     * @return the updated {@link TraineeDto} with new trainer associations
     */
    TraineeDto updateTrainers(String username, Set<Long> newTrainerIds);

    /**
     * Deletes a trainee by their unique ID.
     *
     * @param id the ID of the trainee to delete
     */
    void delete(Long id);
}

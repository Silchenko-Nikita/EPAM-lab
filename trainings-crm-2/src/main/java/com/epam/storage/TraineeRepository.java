package com.epam.storage;

import com.epam.module.entity.Trainee;
import com.epam.module.entity.Trainer;
import com.epam.module.entity.Training;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TraineeRepository extends JpaRepository<Trainee, Long> {
    Optional<Trainee> findByUserUsername(String username);

    @Query("""
        SELECT t FROM Training t
        JOIN t.trainee tr
        JOIN tr.user u
        JOIN t.trainingType type
        LEFT JOIN FETCH t.trainer trainer
        LEFT JOIN FETCH trainer.user
        WHERE u.username = :username
          AND (:startDate IS NULL OR t.startDate >= :startDate)
          AND (:endDate IS NULL OR t.startDate <= :endDate)
          AND (:trainerUsername IS NULL OR trainer.user.username = :trainerUsername)
          AND (:trainingTypeName IS NULL OR type.name = :trainingTypeName)
    """)
    List<Training> findTrainings(
            @Param("username") String username,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            @Param("trainerUsername") String trainerUsername,
            @Param("trainingTypeName") String trainingTypeName
    );

    @Query("""
        SELECT DISTINCT tr FROM Trainer tr
        WHERE tr NOT IN (
            SELECT t FROM Trainee trainee
            JOIN trainee.user u
            JOIN trainee.trainers t
            WHERE u.username = :username
        )
    """)
    List<Trainer> findUnassignedTrainers(@Param("username") String username);
}

package com.epam.storage;

import com.epam.module.entity.Trainer;
import com.epam.module.entity.Training;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TrainerRepository extends JpaRepository<Trainer, Long> {
    Optional<Trainer> findByUserUsername(String username);

    @Query("""
        SELECT t FROM Training t
        JOIN t.trainer tr
        JOIN tr.user u
        JOIN t.trainingType type
        LEFT JOIN FETCH t.trainee trainee
        LEFT JOIN FETCH trainee.user
        WHERE u.username = :username
          AND (:startDate IS NULL OR t.startDate >= :startDate)
          AND (:endDate IS NULL OR t.startDate <= :endDate)
          AND (:traineeUsername IS NULL OR trainee.user.username = :traineeUsername)
          AND (:trainingTypeName IS NULL OR type.name = :trainingTypeName)
    """)
    List<Training> findTrainings(
            @Param("username") String username,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            @Param("traineeUsername") String traineeUsername,
            @Param("trainingTypeName") String trainingTypeName
    );
}

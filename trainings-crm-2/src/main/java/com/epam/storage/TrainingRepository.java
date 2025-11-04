package com.epam.storage;

import com.epam.module.entity.Training;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TrainingRepository extends JpaRepository<Training, Long> {
    Optional<Training> findByName(String name);

    @Query("""
        SELECT t
        FROM Training t
        WHERE
          (
            (:traineeId IS NOT NULL AND t.trainee.id = :traineeId)
            OR
            (:trainerId IS NOT NULL AND t.trainer.id = :trainerId)
          )
          AND t.startDate < :newEnd
        """)
    List<Training> findCandidatesForOverlap(
            @Param("traineeId") Long traineeId,
            @Param("trainerId") Long trainerId,
            @Param("newEnd")    LocalDateTime newEnd
    );
}

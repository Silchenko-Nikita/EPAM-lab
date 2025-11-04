package com.epam.storage;

import com.epam.module.entity.Training;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TrainingRepository extends JpaRepository<Training, Long> {
    Optional<Training> findByStartDate(LocalDateTime username);
    List<Training> findByTrainerUsernameOrderByStartDateAsc(String trainerUsername);

    @Query(value = """
    select case when count(*) > 0 then true else false end
    from training t
    where t.trainer_id = :trainerId
      and t.start_date < :end
      and dateadd('MINUTE', t.duration, t.start_date) > :start
    """, nativeQuery = true)
    boolean existsOverlap(@Param("trainerId") Long trainerId,
                          @Param("start")     LocalDateTime start,
                          @Param("end")    LocalDateTime end);
}

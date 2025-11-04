package com.epam.service.impl;

import com.epam.controller.dto.TrainerTrainingsDurationSummary;
import com.epam.module.entity.Trainer;
import com.epam.module.entity.Training;
import com.epam.service.TrainerService;
import com.epam.service.impl.mapper.TrainerMapper;
import com.epam.storage.TrainerRepository;
import com.epam.storage.TrainingRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Service
@RequiredArgsConstructor
@Transactional
public class TrainerServiceImpl implements TrainerService {
    private final TrainerRepository trainerRepository;
    private final TrainingRepository trainingRepository;
    private final TrainerMapper trainerMapper;

    @Override
    public TrainerTrainingsDurationSummary getTrainingsDurationSummary(String trainerUsername) {
        Trainer trainer = trainerRepository.findByUsername(trainerUsername)
                .orElseThrow(() -> new EntityNotFoundException("Trainer not found: " + trainerUsername));

        List<Training> trainings =
                trainingRepository.findByTrainerUsernameOrderByStartDateAsc(trainerUsername);

        Map<String, Map<String, Integer>> durations = new TreeMap<>();
        for (Training t : trainings) {
            var start = t.getStartDate();
            String year  = Integer.toString(start.getYear());
            String month = String.format("%02d", start.getMonthValue());
            durations.computeIfAbsent(year, y -> new TreeMap<>())
                    .merge(month, t.getDuration(), Integer::sum);
        }

        return trainerMapper.toTrainingsDurationSummary(trainer, durations);
    }
}

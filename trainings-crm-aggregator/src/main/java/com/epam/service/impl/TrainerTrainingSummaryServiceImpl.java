package com.epam.service.impl;

import com.epam.controller.dto.TrainerTrainingsDurationSummary;
import com.epam.controller.dto.TrainingActionRequest;
import com.epam.module.entity.TrainerTrainingSummary;
import com.epam.service.TrainerTrainingSummaryService;
import com.epam.service.impl.mapper.TrainerTrainingSummaryMapper;
import com.epam.storage.TrainerTrainingSummaryRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Log4j2
@Service
@RequiredArgsConstructor
@Transactional
public class TrainerTrainingSummaryServiceImpl implements TrainerTrainingSummaryService {
    private final TrainerTrainingSummaryRepository repository;
    private final TrainerTrainingSummaryMapper mapper;

    @Override
    public void handleActionRequest(TrainingActionRequest req) {
        final String year  = String.format("%04d", req.getStartDate().getYear());
        final String month = String.format("%02d", req.getStartDate().getMonthValue());
        final int minutes  = req.getDuration();

        if (req.getActionType() == TrainingActionRequest.ActionType.ADD) {
            repository.upsertAndIncrement(mapper.toTraining(req));
            LOGGER.info("Upsert+inc for a trainer, {}-{} += {} min", year, month, minutes);
        } else if (req.getActionType() == TrainingActionRequest.ActionType.DELETE) {
            repository.decrementIfExists(mapper.toTraining(req));
            LOGGER.info("dcr if exists for a trainer, {}-{} -= {} min", year, month, minutes);
        }
    }

    @Override
    public TrainerTrainingsDurationSummary getTrainingsDurationSummary(String trainerUsername) {
        TrainerTrainingSummary doc = repository.findByTrainerUsername(trainerUsername)
                .orElseThrow(() -> new EntityNotFoundException("Trainer not found by username"));

        return mapper.toDto(doc);
    }
}

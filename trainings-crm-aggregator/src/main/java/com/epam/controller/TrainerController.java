package com.epam.controller;

import com.epam.controller.dto.TrainerTrainingsDurationSummary;
import com.epam.service.TrainerService;
import com.epam.service.TrainerTrainingSummaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/api/v1/trainer")
@RequiredArgsConstructor
public class TrainerController {
    private final TrainerService trainerService;
    private final TrainerTrainingSummaryService trainerTrainingSummaryService;

    @GetMapping("/trainings-duration-summary")
    public ResponseEntity<?> trainingsDurationSummary(@RequestParam String username) {
        TrainerTrainingsDurationSummary dto = trainerService.getTrainingsDurationSummary(username);
        return ResponseEntity.status(HttpStatus.OK).body(dto);
    }

    @GetMapping("/trainings-duration-summary-mongo-db")
    public ResponseEntity<?> trainingsDurationSummaryMongoDb(@RequestParam String username) {
        TrainerTrainingsDurationSummary dto = trainerTrainingSummaryService.getTrainingsDurationSummary(username);
        return ResponseEntity.status(HttpStatus.OK).body(dto);
    }
}

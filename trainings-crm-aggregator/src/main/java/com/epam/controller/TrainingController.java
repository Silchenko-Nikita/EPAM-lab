package com.epam.controller;

import com.epam.controller.dto.ApiResponse;
import com.epam.controller.dto.TrainingActionRequest;
import com.epam.service.TrainerTrainingSummaryService;
import com.epam.service.TrainingService;
import com.epam.service.messaging.TrainingActionProducer;
import com.epam.service.impl.mapper.TrainingMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/v1/training")
@RequiredArgsConstructor
public class TrainingController {
    private final TrainingService trainingService;
    private final TrainerTrainingSummaryService trainerTrainingSummaryService;

    @PostMapping("/action")
    public ResponseEntity<?> action(@Valid @RequestBody TrainingActionRequest trainingCreateRequest) {
        TrainingService.HandleActionRequestResult requestResult = trainingService.handleActionRequest(trainingCreateRequest);

        if (requestResult == TrainingService.HandleActionRequestResult.ADDED) {
            trainerTrainingSummaryService.handleActionRequest(trainingCreateRequest);
            return ResponseEntity.status(HttpStatus.CREATED).build();
        } else if (requestResult == TrainingService.HandleActionRequestResult.DELETED) {
            trainerTrainingSummaryService.handleActionRequest(trainingCreateRequest);
            return ResponseEntity.status(HttpStatus.OK).build();
        } else if (requestResult == TrainingService.HandleActionRequestResult.CONFLICTED) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(ApiResponse.empty(HttpStatus.CONFLICT.value(), "There is overlap"));
        } else if (requestResult == TrainingService.HandleActionRequestResult.NOT_FOUND) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.empty(HttpStatus.NOT_FOUND.value(), "Training not found"));
        }

        return ResponseEntity
                .status(HttpStatus.OK)
                .build();
    }
}

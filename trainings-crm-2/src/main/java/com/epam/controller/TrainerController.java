package com.epam.controller;

import com.epam.service.impl.mapper.UserCreateResponseMapper;
import com.epam.module.dto.*;
import com.epam.service.TrainerMapperHandlerService;
import com.epam.service.TrainerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping(value = "/api/v1/trainer")
@Tag(name = "Trainer", description = "Trainers management APIs")
@RequiredArgsConstructor
public class TrainerController {
    private final TrainerService trainerService;
    private final UserCreateResponseMapper userCreateResponseMapper;
    private final TrainerMapperHandlerService trainerMapperHandlerService;

    @PostMapping("/registration")
    @Operation(
            summary = "Register trainer",
            description = "Registers trainer and returns data on registered trainer",
            security = {}
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Trainer registered"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<ApiResponse> register(@Valid @RequestBody TrainerCreateRequest trainerCreateDto) {
        TrainerDto createdTrainer = trainerService.create(trainerMapperHandlerService.getTrainerDto(trainerCreateDto));
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.of(201, "Trainer registered",
                        userCreateResponseMapper.toCreateResponse(createdTrainer)));
    }

    @GetMapping("")
    @Operation(
            summary = "Get trainer profile",
            description = "Returns a trainer profile by username"
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Trainer found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Trainer not found")
    })
    public ResponseEntity<ApiResponse> getProfile(@RequestParam String username) {
        TrainerDto trainerDto = trainerService.findByUsername(username);
        return ResponseEntity.ok(ApiResponse.of(200, "Trainer found",
                trainerMapperHandlerService.getGetTrainerResponse(trainerDto)));
    }

    @PutMapping("")
    @Operation(
            summary = "Update trainer",
            description = "Updates trainer and returns data on updated trainer"
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Trainer updated"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid input"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Trainer not found")
    })
    public ResponseEntity<ApiResponse> update(@Valid @RequestBody TrainerUpdateRequest trainerUpdateRequest) {
        TrainerDto trainerDto = trainerService.update(trainerUpdateRequest.getUsername(), trainerUpdateRequest);
        return ResponseEntity.ok(ApiResponse.of(200, "Trainee updated",
                trainerMapperHandlerService.getTrainerUpdateResponse(trainerDto)));
    }

    @GetMapping("/trainings-list")
    @Operation(
            summary = "Get trainer's trainings list by filter",
            description = "Returns trainer's trainers list filtered by criterias: periodFrom, periodTo, trainerName, trainingType"
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Trainer's training list retrieved"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Trainer not found")
    })
    public ResponseEntity<ApiResponse> getTrainingsList(@RequestParam String username,
                                                 @RequestParam(required = false)
                                                 @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
                                                 LocalDateTime periodFrom,
                                                 @RequestParam(required = false)
                                                 @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
                                                 LocalDateTime periodTo,
                                                 @RequestParam(required = false) String traineeName,
                                                 @RequestParam(required = false) String trainingType) {
        trainerService.findByUsername(username);

        TrainingsRequest trainingsRequest = new TrainingsRequest();

        trainingsRequest.setUsername(username);
        trainingsRequest.setStartDate(periodFrom);
        trainingsRequest.setEndDate(periodTo);
        trainingsRequest.setTraineeOrTrainerUsername(traineeName);
        trainingsRequest.setTrainingTypeName(trainingType);

        List<TrainingDto> trainingDtos = trainerService.findTrainings(trainingsRequest);
        List<GetTrainerTrainingResponse> getTrainerTrainingResponses = trainingDtos.stream()
                .map(trainerMapperHandlerService::getGetTrainerTrainingResponse).toList();

        return ResponseEntity.ok(ApiResponse.of(200, "Trainings list collected", getTrainerTrainingResponses));
    }

    @PatchMapping("/activeness")
    @Operation(
            summary = "Toggle trainer's \"active\" status",
            description = "Toggles trainer's \"active\" status"
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Trainer's \"active\" status toggled"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Trainer not found")
    })
    public ResponseEntity<ApiResponse> toggleActiveness(@RequestParam String username) {
        TrainerDto trainerDto = trainerService.toggleActive(username);
        return ResponseEntity.ok(ApiResponse.empty(200,
                "Activeness status was changed to " + trainerDto.isActive()));
    }
}

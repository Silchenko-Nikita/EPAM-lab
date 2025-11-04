package com.epam.controller;

import com.epam.service.impl.mapper.TraineeRestMapper;
import com.epam.service.impl.mapper.UserCreateResponseMapper;
import com.epam.module.dto.*;
import com.epam.service.TraineeMapperHandlerService;
import com.epam.service.TraineeService;
import com.epam.service.TrainerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping(value = "/api/v1/trainee")
@Tag(name = "Trainee", description = "Trainees management APIs")
@RequiredArgsConstructor
public class TraineeController {
    private final TraineeService traineeService;
    private final TrainerService trainerService;
    private final TraineeRestMapper traineeRestMapper;
    private final UserCreateResponseMapper userCreateResponseMapper;
    private final TraineeMapperHandlerService traineeMapperHandlerService;

    @PostMapping("/registration")
    @Operation(
            summary = "Register trainee",
            description = "Registers trainee and returns data on registered trainee",
            security = {}
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Trainee registered"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<ApiResponse> register(@Valid @RequestBody TraineeCreateRequest traineeCreateDto) {
        TraineeDto createdTrainee = traineeService.create(traineeRestMapper.toTraineeDto(traineeCreateDto));
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.of(201, "Trainee registered",
                        userCreateResponseMapper.toCreateResponse(createdTrainee)));
    }

    @GetMapping("")
    @Operation(
            summary = "Get trainee profile",
            description = "Returns a trainee profile by username"
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Trainee found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Trainee not found")
    })
    public ResponseEntity<ApiResponse> getProfile(@RequestParam String username) {
        TraineeDto traineeDto = traineeService.findByUsername(username);

        GetTraineeResponse response = traineeMapperHandlerService.getGetTraineeResponse(traineeDto);
        return ResponseEntity.ok(ApiResponse.of(200, "Trainee found", response));
    }

    @PutMapping("")
    @Operation(
            summary = "Update trainee",
            description = "Updates trainee and returns data on updated trainee"
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Trainee updated"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid input"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Trainee not found")
    })
    public ResponseEntity<ApiResponse> update(@Valid @RequestBody TraineeUpdateRequest traineeUpdateRequest) {
        TraineeDto traineeDto = traineeService.update(traineeUpdateRequest.getUsername(), traineeUpdateRequest);
        TraineeUpdateResponse response = traineeMapperHandlerService.getTraineeUpdateResponse(traineeDto);
        return ResponseEntity.ok(ApiResponse.of(200, "Trainee updated", response));
    }

    @DeleteMapping("")
    @Operation(
            summary = "Delete trainee",
            description = "Deletes trainee"
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Trainee deleted"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Trainee not found")
    })
    public ResponseEntity<ApiResponse> delete(@RequestParam String username) {
        TraineeDto traineeDto = traineeService.findByUsername(username);
        traineeService.delete(traineeDto.getId());
        return ResponseEntity.ok(ApiResponse.empty(200, "Trainee deleted"));
    }

    @PutMapping("/trainers-list")
    @Operation(
            summary = "Update trainee's trainers list",
            description = "Updates trainee's trainers list and returns data on updated trainee's trainers list"
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Trainee's trainers list updated"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid input"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Trainee not found")
    })
    public ResponseEntity<ApiResponse> updateTrainersList(
            @Valid @RequestBody UpdateTraineesTrainersListRequest updateTraineesTrainersListRequest) {
        Set<Long> newTrainerIds = new HashSet<>();
        for (String trainerUsername : updateTraineesTrainersListRequest.getTrainersUsernames()) {
            newTrainerIds.add(trainerService.findByUsername(trainerUsername).getId());
        }

        traineeService.updateTrainers(updateTraineesTrainersListRequest.getUsername(), newTrainerIds);

        List<GetTraineeTrainerResponse> trainersResponseDtos = new ArrayList<>();
        for (Long trainerId : newTrainerIds) {
            trainersResponseDtos.add(traineeMapperHandlerService.getGetTraineeResponseTrainer(trainerService.find(trainerId)));
        }

        return ResponseEntity.ok(ApiResponse.of(200, "Trainers list updated", trainersResponseDtos));
    }

    @GetMapping("/trainings-list")
    @Operation(
            summary = "Get trainee's trainings list by filter",
            description = "Returns trainee's trainers list filtered by criterias: periodFrom, periodTo, trainerName, trainingType"
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Trainee's training list retrieved"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Trainee not found")
    })
    public ResponseEntity<ApiResponse> getTrainingsList(@RequestParam String username,
                                                 @RequestParam(required = false)
                                                 @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
                                                 LocalDateTime periodFrom,
                                                 @RequestParam(required = false)
                                                 @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
                                                 LocalDateTime periodTo,
                                                 @RequestParam(required = false) String trainerName,
                                                 @RequestParam(required = false) String trainingType) {
        traineeService.findByUsername(username);

        TrainingsRequest trainingsRequest = new TrainingsRequest();

        trainingsRequest.setUsername(username);
        trainingsRequest.setStartDate(periodFrom);
        trainingsRequest.setEndDate(periodTo);
        trainingsRequest.setTraineeOrTrainerUsername(trainerName);
        trainingsRequest.setTrainingTypeName(trainingType);

        List<TrainingDto> trainingDtos = traineeService.findTrainings(trainingsRequest);
        List<GetTraineeTrainingResponse> getTraineeTrainingResponses = trainingDtos.stream()
                .map(traineeMapperHandlerService::getGetTraineeTrainingResponse).toList();


        return ResponseEntity.ok(ApiResponse.of(200, "Trainings list collected", getTraineeTrainingResponses));
    }

    @GetMapping("/not-assigned-active-trainers")
    @Operation(
            summary = "Get trainee's not assigned active trainers",
            description = "Returns trainee's not assigned active trainers list"
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Trainee's not assigned active trainers list retrieved"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Trainee not found")
    })
    public ResponseEntity<ApiResponse> notAssignedActiveTrainers(@RequestParam String username) {
        List<TrainerDto> unassignedTrainers = traineeService.findUnassignedTrainers(username);
        List<GetTraineeTrainerResponse> trainersResponse = unassignedTrainers.stream().filter(UserDto::isActive)
                .map(traineeMapperHandlerService::getGetTraineeResponseTrainer).toList();

        return ResponseEntity.ok(ApiResponse.of(200, "Not assigned trainers list collected", trainersResponse));
    }

    @PatchMapping("/activeness")
    @Operation(
            summary = "Toggle trainee's \"active\" status",
            description = "Toggles trainee's \"active\" status"
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Trainee's \"active\" status toggled"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Trainee not found")
    })
    public ResponseEntity<ApiResponse> toggleActiveness(@RequestParam String username) {
        TraineeDto traineeDto = traineeService.toggleActive(username);
        return ResponseEntity.ok(ApiResponse.empty(200,
                "Activeness status was changed to " + traineeDto.isActive()));
    }
}

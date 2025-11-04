package com.epam.controller;

import com.epam.module.dto.*;
import com.epam.service.TrainingMapperHandlerService;
import com.epam.service.TrainingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/api/v1/training")
@RequiredArgsConstructor
public class TrainingController {
    private final TrainingService trainingService;

    @PostMapping("")
    @Operation(
            summary = "Create training",
            description = "Creates training on the given data"
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Training created"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid input"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Overlap")
    })
    public ResponseEntity<ApiResponse> add(@Valid @RequestBody TrainingCreateRequest trainingCreateRequest) {
        TrainingDto createdTraining = trainingService.create(trainingCreateRequest);

        if (createdTraining == null) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(ApiResponse.empty(409, "There is overlap"));
        }

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.empty(201, "Training created"));
    }

    @DeleteMapping("")
    @Operation(
            summary = "Delete training",
            description = "Deletes training"
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Training deleted"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Training not found")
    })
    public ResponseEntity<ApiResponse> delete(@RequestParam String name) {
        trainingService.delete(name);
        return ResponseEntity.ok(ApiResponse.empty(200, "Training deleted"));
    }
}

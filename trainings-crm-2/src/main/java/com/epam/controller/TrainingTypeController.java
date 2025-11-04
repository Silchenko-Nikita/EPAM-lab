package com.epam.controller;

import com.epam.module.dto.ApiResponse;
import com.epam.module.dto.TrainingTypeDto;
import com.epam.service.TrainingTypeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/api/v1/training-type")
@RequiredArgsConstructor
public class TrainingTypeController {
    private final TrainingTypeService trainingTypeService;

    @GetMapping("/all")
    @Operation(
            summary = "Retrieve all training types",
            description = "Retrieves all training types"
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Training types retrieved")
    })
    public ResponseEntity<ApiResponse> getAll() {
        Page<TrainingTypeDto> trainingTypesDtosPage = trainingTypeService.findAll(Pageable.unpaged());
        return ResponseEntity.ok(ApiResponse.of(200, "Training types collected", trainingTypesDtosPage.get().toList()));
    }
}

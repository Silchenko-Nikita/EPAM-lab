package com.epam.exception;

import com.epam.module.dto.ApiResponse;
import com.epam.service.messaging.exception.AggregatorUnavailableException;
import com.epam.service.messaging.exception.TrainingNotFoundException;
import com.epam.service.messaging.exception.TrainingOverlapException;
import com.epam.service.impl.exception.DuplicateTrainingNameException;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(LockedException.class)
    public ResponseEntity<ApiResponse> handleLockedException(LockedException e) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ApiResponse.empty(403, "Account is locked"));
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiResponse> handleAuthenticationException(AuthenticationException e) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.empty(401, "Invalid credentials"));
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ApiResponse> handleNotFound(EntityNotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.empty(404, "Entity not found"));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse> handleValidationException(MethodArgumentNotValidException e) {
        String errorMessage = e.getBindingResult().getFieldErrors().stream()
                .map(fieldError -> fieldError.getField() + ": " + fieldError.getDefaultMessage())
                .findFirst()
                .orElse("Validation error");

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.empty(400, errorMessage));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse> handleBadJson(HttpMessageNotReadableException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.empty(400, "Malformed JSON or incorrect data format"));
    }

    @ExceptionHandler(MissingRequestHeaderException.class)
    public ResponseEntity<ApiResponse> handleMissingRequestHeaderException(MissingRequestHeaderException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.empty(400, "Missing required request header"));
    }

    @ExceptionHandler(TrainingNotFoundException.class)
    public ResponseEntity<ApiResponse> handleTrainingNotFoundException(TrainingNotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.empty(404, e.getMessage()));
    }

    @ExceptionHandler(TrainingOverlapException.class)
    public ResponseEntity<ApiResponse> handleTrainingOverlapException(TrainingOverlapException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ApiResponse.empty(409, e.getMessage()));
    }

    @ExceptionHandler(DuplicateTrainingNameException.class)
    public ResponseEntity<ApiResponse> handleDuplicate(DuplicateTrainingNameException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ApiResponse.empty(409, "Training name already exists"));
    }

    @ExceptionHandler(AggregatorUnavailableException.class)
    public ResponseEntity<ApiResponse> handleAggregatorUnavailableException(AggregatorUnavailableException e) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(ApiResponse.empty(503, e.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse> handleGeneral(Exception e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.empty(500, "Internal server error"));
    }
}

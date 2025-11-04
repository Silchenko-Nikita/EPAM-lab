package com.epam.service.impl.exception;

public class DuplicateTrainingNameException extends RuntimeException {
    public DuplicateTrainingNameException(String message) {
        super(message);
    }
}

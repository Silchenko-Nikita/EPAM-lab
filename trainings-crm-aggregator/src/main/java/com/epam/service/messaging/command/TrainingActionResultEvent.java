package com.epam.service.messaging.command;

import lombok.Data;

@Data
public class TrainingActionResultEvent {
    public enum Result { ADDED, CONFLICTED, DELETED, NOT_FOUND, NO_ACTION }

    private String correlationId;
    private Result result;
    private String message;
}

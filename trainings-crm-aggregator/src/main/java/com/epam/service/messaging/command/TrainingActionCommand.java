package com.epam.service.messaging.command;

import lombok.Data;
import lombok.ToString;

import java.time.LocalDateTime;

@Data
public class TrainingActionCommand {
    public enum ActionType { ADD, DELETE }

    private String correlationId;

    @ToString.Exclude
    private String trainerUsername;

    @ToString.Exclude
    private String trainerFirstName;

    @ToString.Exclude
    private String trainerLastName;

    private boolean trainerActive;
    private LocalDateTime startDate;
    private int duration;
    private ActionType actionType;
}

package com.epam.service.messaging;

import com.epam.service.messaging.command.TrainingActionCommand;

public interface TrainingActionProducer {
    String send(TrainingActionCommand cmd);
}

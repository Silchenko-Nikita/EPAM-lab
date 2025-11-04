package com.epam.service.messaging;

import com.epam.service.messaging.command.TrainingActionCommand;
import jakarta.jms.JMSException;
import jakarta.jms.Session;
import jakarta.jms.Message;

public interface TrainingActionConsumer {
    void onCommand(TrainingActionCommand cmd, Session session, Message inbound) throws JMSException;
}

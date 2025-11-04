package com.epam.service.messaging;

import com.epam.config.JmsConfig;
import com.epam.service.messaging.command.TrainingActionCommand;
import com.epam.service.messaging.command.TrainingActionResultEvent;
import com.epam.service.messaging.exception.AggregatorUnavailableException;
import jakarta.jms.Message;
import lombok.RequiredArgsConstructor;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.jms.support.converter.MessageConverter;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class TrainingActionJmsClient {
    private final JmsTemplate jmsTemplate;
    private final MessageConverter messageConverter;
    private final JmsAuthHeaderPostProcessor auth;

    private static final String QUEUE = JmsConfig.TRAINING_ACTION_CMD_Q;

    public TrainingActionResultEvent postTrainingAction(TrainingActionCommand cmd) {
        String correlationId = UUID.randomUUID().toString();
        cmd.setCorrelationId(correlationId);

        try {
            Message reply = jmsTemplate.sendAndReceive(QUEUE, session -> {
                Message msg = messageConverter.toMessage(cmd, session);
                msg.setJMSCorrelationID(correlationId);
                return auth.postProcessMessage(msg);
            });

            if (reply == null) {
                throw new AggregatorUnavailableException("No reply from aggregator (timeout)");
            }

            Object payload = messageConverter.fromMessage(reply);
            if (!(payload instanceof TrainingActionResultEvent event)) {
                throw new AggregatorUnavailableException(
                        "Unexpected reply type: " + payload.getClass().getName()
                );
            }
            return event;

        } catch (org.springframework.jms.JmsException e) {
            throw new AggregatorUnavailableException("JMS connection failure: " + e.getMessage());
        } catch (Exception e) {
            throw new AggregatorUnavailableException("Failed to read JMS reply: " + e.getMessage());
        }
    }
}

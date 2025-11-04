package com.epam.service.impl.messaging;

import com.epam.config.JmsConfig;
import com.epam.security.ServiceTokenProvider;
import com.epam.service.messaging.TrainingActionProducer;
import com.epam.service.messaging.command.TrainingActionCommand;
import lombok.RequiredArgsConstructor;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TrainingActionProducerImpl implements TrainingActionProducer {
    private final JmsTemplate jmsTemplate;
    private final ServiceTokenProvider tokenProvider;

    @Override
    public String send(TrainingActionCommand cmd) {
        String correlationId = UUID.randomUUID().toString();
        cmd.setCorrelationId(correlationId);
        jmsTemplate.convertAndSend(JmsConfig.TRAINING_ACTION_CMD_Q, cmd, m -> {
            m.setJMSCorrelationID(correlationId);
            m.setStringProperty("actionType", cmd.getActionType().name());
            m.setStringProperty("Authorization", "Bearer " + tokenProvider.getToken());
            return m;
        });
        return correlationId;
    }
}

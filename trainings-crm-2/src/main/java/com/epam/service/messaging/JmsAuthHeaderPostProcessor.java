package com.epam.service.messaging;

import com.epam.security.auth.ServiceTokenProvider;
import jakarta.jms.JMSException;
import jakarta.jms.Message;
import lombok.RequiredArgsConstructor;
import org.springframework.jms.core.MessagePostProcessor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class JmsAuthHeaderPostProcessor implements MessagePostProcessor {

    private final ServiceTokenProvider tokenProvider;

    @Override
    public Message postProcessMessage(Message message) throws JMSException {
        String jwt = tokenProvider.getToken();
        message.setStringProperty("Authorization", "Bearer " + jwt);
        return message;
    }
}

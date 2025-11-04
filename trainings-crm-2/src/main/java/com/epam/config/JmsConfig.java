package com.epam.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.jms.ConnectionFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.jms.annotation.EnableJms;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.jms.support.converter.MappingJackson2MessageConverter;
import org.springframework.jms.support.converter.MessageConverter;
import org.springframework.jms.support.converter.MessageType;

@Configuration
@EnableJms
public class JmsConfig {
    public static final String TRAINING_ACTION_CMD_Q = "training.action.command";

    @Bean
    public MessageConverter jacksonJmsMessageConverter(ObjectMapper om) {
        var c = new MappingJackson2MessageConverter();
        c.setTargetType(MessageType.TEXT);
        c.setTypeIdPropertyName("_type");
        c.setObjectMapper(om);
        return c;
    }

    @Bean
    public JmsTemplate jmsTemplate(ConnectionFactory cf, MessageConverter converter) {
        JmsTemplate t = new JmsTemplate(cf);
        t.setMessageConverter(converter);
        t.setReceiveTimeout(2500);
        return t;
    }
}

package com.epam.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Profile("it")
@RestController
@RequestMapping("/internal/test")
@RequiredArgsConstructor
public class TestMaintenanceController {
    private final JdbcTemplate jdbc;
    private final JmsTemplate jmsTemplate;

    @PostMapping("/cleanup-db")
    public void cleanupDb() {
        jdbc.execute("SET REFERENTIAL_INTEGRITY FALSE");
        jdbc.execute("TRUNCATE TABLE trainer");
        jdbc.execute("TRUNCATE TABLE training");
        jdbc.execute("SET REFERENTIAL_INTEGRITY TRUE");
    }

    @PostMapping("/cleanup-queues")
    public void cleanupQueues() {
        long old = jmsTemplate.getReceiveTimeout();
        try {
            jmsTemplate.setReceiveTimeout(100);
            while (jmsTemplate.receive("training.action.cmd.q") != null) {}
            while (jmsTemplate.receive("training.action.reply.q") != null) {}
        } finally {
            jmsTemplate.setReceiveTimeout(old);
        }
    }
}

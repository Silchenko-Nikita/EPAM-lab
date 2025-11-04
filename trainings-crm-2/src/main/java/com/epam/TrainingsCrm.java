package com.epam;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@EnableFeignClients
@SpringBootApplication
public class TrainingsCrm {
    public static void main(String[] args) {
        SpringApplication.run(TrainingsCrm.class, args);
    }
}

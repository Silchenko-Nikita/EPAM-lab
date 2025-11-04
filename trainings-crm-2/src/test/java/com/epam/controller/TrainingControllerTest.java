package com.epam.controller;

import com.epam.module.dto.TrainingCreateRequest;
import com.epam.module.dto.TrainingDto;
import com.epam.service.TrainingMapperHandlerService;
import com.epam.service.TrainingService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class TrainingControllerTest {

    private MockMvc mockMvc;

    @Mock
    private TrainingService trainingService;

    @InjectMocks
    private TrainingController trainingController;

    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(trainingController).build();
    }

    @Test
    void testAdd_shouldReturnCreated() throws Exception {
        TrainingCreateRequest request = new TrainingCreateRequest();
        request.setTraineeUsername("john.doe");
        request.setTrainerUsername("trainer.a");
        request.setName("Morning Training");
        request.setTrainingType("Cardio");
        request.setStartDate(LocalDateTime.of(2023, 1, 1, 10, 0));
        request.setDuration(60);

        TrainingDto trainingDto = new TrainingDto();

        Mockito.when(trainingService.create((TrainingCreateRequest) any())).thenReturn(trainingDto);

        mockMvc.perform(post("/api/v1/training")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(201))
                .andExpect(jsonPath("$.message").value("Training created"))
                .andExpect(jsonPath("$.detail.data").doesNotExist());
    }
}

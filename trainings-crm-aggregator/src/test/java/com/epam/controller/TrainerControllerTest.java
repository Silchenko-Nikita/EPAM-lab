package com.epam.controller;

import com.epam.controller.dto.TrainerTrainingsDurationSummary;
import com.epam.service.TrainerService;
import com.epam.service.TrainerTrainingSummaryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Map;
import java.util.TreeMap;

import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class TrainerControllerTest {
    @Mock
    private TrainerService trainerService;

    @Mock
    private TrainerTrainingSummaryService trainerTrainingSummaryService;

    @Captor
    private ArgumentCaptor<String> usernameCaptor;

    private MockMvc mockMvc;

    private static final String URL = "/api/v1/trainer/trainings-duration-summary";
    private static final String URL_MONGO_DB = "/api/v1/trainer/trainings-duration-summary-mongo-db";

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new TrainerController(trainerService,
                                                    trainerTrainingSummaryService)).build();
    }

    @Test
    void getSummary_ok_200_withBody() throws Exception {
        var dto = new TrainerTrainingsDurationSummary();
        dto.setTrainerUsername("John.Smith");
        dto.setTrainerFirstName("John");
        dto.setTrainerLastName("Smith");
        dto.setTrainerActive(true);
        Map<String, Map<String, Integer>> durations = new TreeMap<>();
        durations.put("2025", new TreeMap<>(Map.of("01", 75, "02", 90)));
        dto.setDurationsByYearsAndMonths(durations);

        when(trainerService.getTrainingsDurationSummary("John.Smith")).thenReturn(dto);

        mockMvc.perform(get(URL).param("username", "John.Smith")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.trainerUsername", is("John.Smith")))
                .andExpect(jsonPath("$.trainerFirstName", is("John")))
                .andExpect(jsonPath("$.trainerLastName", is("Smith")))
                .andExpect(jsonPath("$.trainerActive", is(true)))
                .andExpect(jsonPath("$.durationsByYearsAndMonths.2025.01", is(75)))
                .andExpect(jsonPath("$.durationsByYearsAndMonths.2025.02", is(90)));

        verify(trainerService).getTrainingsDurationSummary(usernameCaptor.capture());
        org.assertj.core.api.Assertions.assertThat(usernameCaptor.getValue()).isEqualTo("John.Smith");
        verifyNoMoreInteractions(trainerService);
    }
    @Test
    void getSummaryMongoDb_ok_200_withBody() throws Exception {
        var dto = new TrainerTrainingsDurationSummary();
        dto.setTrainerUsername("John.Smith");
        dto.setTrainerFirstName("John");
        dto.setTrainerLastName("Smith");
        dto.setTrainerActive(true);
        Map<String, Map<String, Integer>> durations = new TreeMap<>();
        durations.put("2025", new TreeMap<>(Map.of("01", 75, "02", 90)));
        dto.setDurationsByYearsAndMonths(durations);

        when(trainerTrainingSummaryService.getTrainingsDurationSummary("John.Smith")).thenReturn(dto);

        mockMvc.perform(get(URL_MONGO_DB).param("username", "John.Smith")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.trainerUsername", is("John.Smith")))
                .andExpect(jsonPath("$.trainerFirstName", is("John")))
                .andExpect(jsonPath("$.trainerLastName", is("Smith")))
                .andExpect(jsonPath("$.trainerActive", is(true)))
                .andExpect(jsonPath("$.durationsByYearsAndMonths.2025.01", is(75)))
                .andExpect(jsonPath("$.durationsByYearsAndMonths.2025.02", is(90)));

        verify(trainerTrainingSummaryService).getTrainingsDurationSummary(usernameCaptor.capture());
        org.assertj.core.api.Assertions.assertThat(usernameCaptor.getValue()).isEqualTo("John.Smith");
        verifyNoMoreInteractions(trainerService);
    }
}

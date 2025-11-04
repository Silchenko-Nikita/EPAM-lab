package com.epam.controller;

import com.epam.controller.dto.TrainingActionRequest;
import com.epam.service.TrainerTrainingSummaryService;
import com.epam.service.TrainingService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class TrainingControllerTest {

    @Mock
    private TrainingService trainingService;

    @Mock
    private TrainerTrainingSummaryService trainerTrainingSummaryService;

    @Captor
    private ArgumentCaptor<TrainingActionRequest> requestCaptor;

    private MockMvc mockMvc;
    private ObjectMapper mapper;

    private final String URL = "/api/v1/training/action";

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new TrainingController(trainingService, trainerTrainingSummaryService))
                .build();

        mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
    }

    private String addJson() throws Exception {
        var req = new TrainingActionRequest();
        req.setActionType(TrainingActionRequest.ActionType.ADD);
        req.setTrainerUsername("John.Smith");
        req.setTrainerFirstName("John");
        req.setTrainerLastName("Smith");
        req.setTrainerActive(true);
        req.setStartDate(LocalDateTime.of(2025, 9, 1, 10, 0));
        req.setDuration(90);
        return mapper.writeValueAsString(req);
    }

    private String deleteJson() throws Exception {
        var req = new TrainingActionRequest();
        req.setActionType(TrainingActionRequest.ActionType.DELETE);
        req.setTrainerUsername("John.Smith");
        req.setTrainerFirstName("John");
        req.setTrainerLastName("Smith");
        req.setStartDate(LocalDateTime.of(2025, 9, 1, 10, 0));
        req.setDuration(90);
        return mapper.writeValueAsString(req);
    }

    @Test
    void action_added_201() throws Exception {
        when(trainingService.handleActionRequest(any()))
                .thenReturn(TrainingService.HandleActionRequestResult.ADDED);

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(addJson()))
                .andExpect(status().isCreated())
                .andExpect(content().string(""));

        verify(trainingService).handleActionRequest(requestCaptor.capture());
        verify(trainerTrainingSummaryService).handleActionRequest(requestCaptor.getValue());
        TrainingActionRequest passed = requestCaptor.getValue();
        assertThat(passed.getActionType()).isEqualTo(TrainingActionRequest.ActionType.ADD);
        assertThat(passed.getTrainerUsername()).isEqualTo("John.Smith");
        assertThat(passed.getStartDate()).isEqualTo(LocalDateTime.of(2025, 9, 1, 10, 0));
        assertThat(passed.getDuration()).isEqualTo(90);
    }

    @Test
    void action_deleted_200() throws Exception {
        when(trainingService.handleActionRequest(any()))
                .thenReturn(TrainingService.HandleActionRequestResult.DELETED);

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(deleteJson()))
                .andExpect(status().isOk())
                .andExpect(content().string(""));

        verify(trainerTrainingSummaryService).handleActionRequest(any());
    }

    @Test
    void action_conflicted_409_withBody() throws Exception {
        when(trainingService.handleActionRequest(any()))
                .thenReturn(TrainingService.HandleActionRequestResult.CONFLICTED);

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(addJson()))
                .andExpect(status().isConflict())
                .andExpect(content().string(Matchers.containsString("There is overlap")));

        verifyNoInteractions(trainerTrainingSummaryService);
    }

    @Test
    void action_notFound_404_withBody() throws Exception {
        when(trainingService.handleActionRequest(any()))
                .thenReturn(TrainingService.HandleActionRequestResult.NOT_FOUND);

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(deleteJson()))
                .andExpect(status().isNotFound())
                .andExpect(content().string(Matchers.containsString("Training not found")));

        verifyNoInteractions(trainerTrainingSummaryService);
    }

    @Test
    void action_noAction_200() throws Exception {
        when(trainingService.handleActionRequest(any()))
                .thenReturn(TrainingService.HandleActionRequestResult.NO_ACTION);

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(addJson()))
                .andExpect(status().isOk())
                .andExpect(content().string(""));

        verifyNoInteractions(trainerTrainingSummaryService);
    }
}

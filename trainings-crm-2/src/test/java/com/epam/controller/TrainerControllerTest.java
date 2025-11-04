package com.epam.controller;

import com.epam.module.dto.*;
import com.epam.service.TrainerMapperHandlerService;
import com.epam.service.TrainerService;
import com.epam.service.impl.mapper.UserCreateResponseMapper;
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
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class TrainerControllerTest {

    private MockMvc mockMvc;

    @Mock
    private TrainerService trainerService;

    @Mock
    private UserCreateResponseMapper userCreateResponseMapper;

    @Mock
    private TrainerMapperHandlerService trainerMapperHandlerService;

    @InjectMocks
    private TrainerController trainerController;

    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(trainerController)
                .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
                .build();
    }

    @Test
    void testRegister_shouldReturnCreated() throws Exception {
        TrainerCreateRequest request = new TrainerCreateRequest();
        request.setFirstName("John");
        request.setLastName("Doe");
        request.setSpecialization("Yoga");

        TrainerDto trainerDto = new TrainerDto();
        trainerDto.setId(1L);
        trainerDto.setFirstName("John");
        trainerDto.setLastName("Doe");

        UserCreateResponse responseDto = new UserCreateResponse();
        responseDto.setUsername("John.Doe");
        responseDto.setPassword("1234567890");

        when(trainerMapperHandlerService.getTrainerDto(any())).thenReturn(trainerDto);
        when(trainerService.create(any())).thenReturn(trainerDto);
        when(userCreateResponseMapper.toCreateResponse((TrainerDto) any())).thenReturn(responseDto);

        mockMvc.perform(post("/api/v1/trainer/registration")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(201))
                .andExpect(jsonPath("$.message").value("Trainer registered"))
                .andExpect(jsonPath("$.details.data.username").value("John.Doe"))
                .andExpect(jsonPath("$.details.data.password").value("1234567890"));
    }

    @Test
    void testGetProfile_shouldReturnTraineeInfo() throws Exception {
        String username = "John.Doe";

        TrainerDto trainerDto = new TrainerDto();
        trainerDto.setUsername(username);
        trainerDto.setFirstName("John");
        trainerDto.setLastName("Doe");

        GetTrainerResponse response = new GetTrainerResponse();
        response.setFirstName("John");
        response.setLastName("Doe");
        response.setSpecialization("Yoga");
        response.setActive(true);
        response.setTrainees(Collections.emptySet());

        when(trainerService.findByUsername(username)).thenReturn(trainerDto);
        when(trainerMapperHandlerService.getGetTrainerResponse(trainerDto)).thenReturn(response);

        mockMvc.perform(get("/api/v1/trainer")
                        .param("username", username)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Trainer found"))
                .andExpect(jsonPath("$.details.data.firstName").value("John"))
                .andExpect(jsonPath("$.details.data.lastName").value("Doe"))
                .andExpect(jsonPath("$.details.data.specialization").value("Yoga"))
                .andExpect(jsonPath("$.details.data.active").value(true))
                .andExpect(jsonPath("$.details.data.trainees").isArray());
    }

    @Test
    void testUpdate_shouldReturnOk() throws Exception {
        TrainerUpdateRequest updateDto = new TrainerUpdateRequest();
        updateDto.setUsername("John.Doe");
        updateDto.setFirstName("John");
        updateDto.setLastName("Doe");
        updateDto.setSpecialization("Yoga");
        updateDto.setActive(true);

        TrainerDto traineeDto = new TrainerDto();
        traineeDto.setUsername("John.Doe");
        traineeDto.setFirstName("John");
        traineeDto.setLastName("Doe");
        traineeDto.setSpecialization(1L);
        traineeDto.setActive(true);

        TrainerUpdateResponse responseDto = new TrainerUpdateResponse();
        responseDto.setUsername("John.Doe");
        responseDto.setFirstName("John");
        responseDto.setLastName("Doe");
        responseDto.setSpecialization("Yoga");
        responseDto.setActive(true);
        responseDto.setTrainees(Collections.emptySet());

        Mockito.when(trainerService.update(eq("John.Doe"), any(TrainerUpdateRequest.class)))
                .thenReturn(traineeDto);
        Mockito.when(trainerMapperHandlerService.getTrainerUpdateResponse(traineeDto))
                .thenReturn(responseDto);

        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        mockMvc = MockMvcBuilders.standaloneSetup(trainerController)
                .setMessageConverters(new MappingJackson2HttpMessageConverter(mapper))
                .build();

        mockMvc.perform(put("/api/v1/trainer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Trainee updated"))
                .andExpect(jsonPath("$.details.data.username").value("John.Doe"))
                .andExpect(jsonPath("$.details.data.firstName").value("John"))
                .andExpect(jsonPath("$.details.data.lastName").value("Doe"))
                .andExpect(jsonPath("$.details.data.specialization").value("Yoga"))
                .andExpect(jsonPath("$.details.data.active").value(true));
    }

    @Test
    void testGetTrainingsList_shouldReturnOk() throws Exception {
        String username = "traineeUser";
        LocalDateTime from = LocalDateTime.of(2025, 7, 24, 0, 0);
        LocalDateTime to = LocalDateTime.of(2025, 7, 26, 23, 59);

        TrainingDto training1 = new TrainingDto();
        training1.setName("Strength Training");
        training1.setStartDate(LocalDateTime.of(2025, 7, 26, 11, 50));
        training1.setDuration(60);
        training1.setTrainingTypeId(1L);
        training1.setTrainerId(1L);
        training1.setTraineeId(2L);

        TrainingDto training2 = new TrainingDto();
        training2.setName("Cardio Session");
        training2.setStartDate(LocalDateTime.of(2025, 7, 25, 11, 50));
        training2.setDuration(45);
        training2.setTrainingTypeId(1L);
        training2.setTrainerId(2L);
        training2.setTraineeId(3L);

        List<TrainingDto> trainingDtos = List.of(training1, training2);

        GetTrainerTrainingResponse response1 = new GetTrainerTrainingResponse();
        response1.setName(training1.getName());
        response1.setStartDate(training1.getStartDate());
        response1.setDuration(training1.getDuration());
        response1.setTrainingType("Strength Training");
        response1.setTraineeUsername("John.Doe");

        GetTrainerTrainingResponse response2 = new GetTrainerTrainingResponse();
        response2.setName(training2.getName());
        response2.setStartDate(training2.getStartDate());
        response2.setDuration(training2.getDuration());
        response2.setTrainingType("Cardio Session");
        response2.setTraineeUsername("John.Doe1");

        Mockito.when(trainerService.findByUsername(username)).thenReturn(new TrainerDto());
        Mockito.when(trainerService.findTrainings(any(TrainingsRequest.class))).thenReturn(trainingDtos);
        Mockito.when(trainerMapperHandlerService.getGetTrainerTrainingResponse(training1)).thenReturn(response1);
        Mockito.when(trainerMapperHandlerService.getGetTrainerTrainingResponse(training2)).thenReturn(response2);

        mockMvc.perform(get("/api/v1/trainer/trainings-list")
                        .param("username", username)
                        .param("periodFrom", from.toString())
                        .param("periodTo", to.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Trainings list collected"))
                .andExpect(jsonPath("$.details.data[0].name").value("Strength Training"))
                .andExpect(jsonPath("$.details.data[1].name").value("Cardio Session"));
    }

    @Test
    void testToggleActiveness_shouldReturnOkAndUpdateStatus() throws Exception {
        String username = "John.Doe";

        TrainerDto updatedTrainer = new TrainerDto();
        updatedTrainer.setId(1L);
        updatedTrainer.setUsername(username);
        updatedTrainer.setActive(true);

        Mockito.when(trainerService.toggleActive(username)).thenReturn(updatedTrainer);

        mockMvc.perform(patch("/api/v1/trainer/activeness")
                        .param("username", username))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Activeness status was changed to true"))
                .andExpect(jsonPath("$.details.data").doesNotExist());
    }

    @Test
    void testToggleActiveness_fromTrueToFalse_shouldReturnOkAndUpdateStatus() throws Exception {
        String username = "John.Doe";

        TrainerDto updatedTrainer = new TrainerDto();
        updatedTrainer.setId(1L);
        updatedTrainer.setUsername(username);
        updatedTrainer.setActive(false);

        Mockito.when(trainerService.toggleActive(username)).thenReturn(updatedTrainer);

        mockMvc.perform(patch("/api/v1/trainer/activeness")
                        .param("username", username))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Activeness status was changed to false"))
                .andExpect(jsonPath("$.details.data").doesNotExist());
    }
}

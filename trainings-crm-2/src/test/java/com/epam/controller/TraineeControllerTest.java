package com.epam.controller;

import com.epam.module.dto.*;
import com.epam.service.TraineeMapperHandlerService;
import com.epam.service.TraineeService;
import com.epam.service.TrainerService;
import com.epam.service.impl.mapper.TraineeRestMapper;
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

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class TraineeControllerTest {

    private MockMvc mockMvc;

    @Mock
    private TraineeService traineeService;

    @Mock
    private TrainerService trainerService;

    @Mock
    private TraineeRestMapper traineeRestMapper;

    @Mock
    private UserCreateResponseMapper userCreateResponseMapper;

    @Mock
    private TraineeMapperHandlerService traineeMapperHandlerService;

    @InjectMocks
    private TraineeController traineeController;

    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(traineeController)
                .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
                .build();
    }

    @Test
    void testRegister_shouldReturnCreated() throws Exception {
        TraineeCreateRequest request = new TraineeCreateRequest();
        request.setFirstName("John");
        request.setLastName("Doe");
        request.setDateOfBirth(LocalDate.of(1990, 1, 1));
        request.setAddress("address");

        TraineeDto traineeDto = new TraineeDto();
        traineeDto.setId(1L);
        traineeDto.setFirstName("John");
        traineeDto.setLastName("Doe");

        UserCreateResponse responseDto = new UserCreateResponse();
        responseDto.setUsername("John.Doe");
        responseDto.setPassword("1234567890");

        when(traineeRestMapper.toTraineeDto(any())).thenReturn(traineeDto);
        when(traineeService.create(any())).thenReturn(traineeDto);
        when(userCreateResponseMapper.toCreateResponse((TraineeDto) any())).thenReturn(responseDto);

        mockMvc.perform(post("/api/v1/trainee/registration")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(201))
                .andExpect(jsonPath("$.message").value("Trainee registered"))
                .andExpect(jsonPath("$.details.data.username").value("John.Doe"))
                .andExpect(jsonPath("$.details.data.password").value("1234567890"));
    }

    @Test
    void testGetProfile_shouldReturnTraineeInfo() throws Exception {
        String username = "John.Doe";

        TraineeDto traineeDto = new TraineeDto();
        traineeDto.setUsername(username);
        traineeDto.setFirstName("John");
        traineeDto.setLastName("Doe");

        GetTraineeResponse response = new GetTraineeResponse();
        response.setFirstName("John");
        response.setLastName("Doe");
        response.setDateOfBirth(LocalDate.of(1990, 1, 1));
        response.setAddress("123 Street");
        response.setActive(true);
        response.setTrainers(Collections.emptySet());

        when(traineeService.findByUsername(username)).thenReturn(traineeDto);
        when(traineeMapperHandlerService.getGetTraineeResponse(traineeDto)).thenReturn(response);

        mockMvc.perform(get("/api/v1/trainee")
                        .param("username", username)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Trainee found"))
                .andExpect(jsonPath("$.details.data.firstName").value("John"))
                .andExpect(jsonPath("$.details.data.lastName").value("Doe"))
                .andExpect(jsonPath("$.details.data.dateOfBirth").value("1990-01-01"))
                .andExpect(jsonPath("$.details.data.address").value("123 Street"))
                .andExpect(jsonPath("$.details.data.active").value(true))
                .andExpect(jsonPath("$.details.data.trainers").isArray());
    }

    @Test
    void testUpdate_shouldReturnOk() throws Exception {
        TraineeUpdateRequest updateDto = new TraineeUpdateRequest();
        updateDto.setUsername("John.Doe");
        updateDto.setFirstName("John");
        updateDto.setLastName("Doe");
        updateDto.setDateOfBirth(LocalDate.of(1990, 1, 1));
        updateDto.setAddress("New Street 123");
        updateDto.setActive(true);

        TraineeDto traineeDto = new TraineeDto();
        traineeDto.setUsername("John.Doe");
        traineeDto.setFirstName("John");
        traineeDto.setLastName("Doe");
        traineeDto.setDateOfBirth(LocalDate.of(1990, 1, 1));
        traineeDto.setAddress("New Street 123");
        traineeDto.setActive(true);

        TraineeUpdateResponse responseDto = new TraineeUpdateResponse();
        responseDto.setUsername("John.Doe");
        responseDto.setFirstName("John");
        responseDto.setLastName("Doe");
        responseDto.setDateOfBirth(LocalDate.of(1990, 1, 1));
        responseDto.setAddress("New Street 123");
        responseDto.setActive(true);
        responseDto.setTrainers(Collections.emptySet());

        Mockito.when(traineeService.update(eq("John.Doe"), any(TraineeUpdateRequest.class)))
                .thenReturn(traineeDto);
        Mockito.when(traineeMapperHandlerService.getTraineeUpdateResponse(traineeDto))
                .thenReturn(responseDto);

        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        mockMvc = MockMvcBuilders.standaloneSetup(traineeController)
                .setMessageConverters(new MappingJackson2HttpMessageConverter(mapper))
                .build();

        mockMvc.perform(put("/api/v1/trainee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Trainee updated"))
                .andExpect(jsonPath("$.details.data.username").value("John.Doe"))
                .andExpect(jsonPath("$.details.data.firstName").value("John"))
                .andExpect(jsonPath("$.details.data.lastName").value("Doe"))
                .andExpect(jsonPath("$.details.data.dateOfBirth").value("1990-01-01"))
                .andExpect(jsonPath("$.details.data.address").value("New Street 123"))
                .andExpect(jsonPath("$.details.data.active").value(true));
    }

    @Test
    void testDelete_shouldReturnOk() throws Exception {
        String username = "John.Doe";

        TraineeDto traineeDto = new TraineeDto();
        traineeDto.setId(1L);
        traineeDto.setUsername(username);

        when(traineeService.findByUsername(username)).thenReturn(traineeDto);

        mockMvc.perform(delete("/api/v1/trainee")
                        .param("username", username))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Trainee deleted"))
                .andExpect(jsonPath("$.details.data").doesNotExist());

        verify(traineeService).findByUsername(username);
        verify(traineeService).delete(1L);
    }

    @Test
    void testUpdateTrainersList_shouldReturnOk() throws Exception {
        UpdateTraineesTrainersListRequest request = new UpdateTraineesTrainersListRequest();
        request.setUsername("John.Doe");
        request.setTrainersUsernames(Set.of("trainer1", "trainer2"));

        TrainerDto trainer1 = new TrainerDto();
        trainer1.setId(101L);
        trainer1.setUsername("trainer1");

        TrainerDto trainer2 = new TrainerDto();
        trainer2.setId(102L);
        trainer2.setUsername("trainer2");

        GetTraineeTrainerResponse response1 = new GetTraineeTrainerResponse();
        response1.setUsername("trainer1");
        response1.setFirstName("Trainer");
        response1.setLastName("One");

        GetTraineeTrainerResponse response2 = new GetTraineeTrainerResponse();
        response2.setUsername("trainer2");
        response2.setFirstName("Trainer");
        response2.setLastName("Two");

        Mockito.when(trainerService.findByUsername("trainer1")).thenReturn(trainer1);
        Mockito.when(trainerService.findByUsername("trainer2")).thenReturn(trainer2);

        TraineeDto mockedTraineeDto = new TraineeDto();
        mockedTraineeDto.setId(1L);
        mockedTraineeDto.setUsername("John.Doe");
        mockedTraineeDto.setFirstName("John");
        mockedTraineeDto.setLastName("Doe");
        mockedTraineeDto.setDateOfBirth(LocalDate.of(1990, 1, 1));
        mockedTraineeDto.setAddress("123 Main St");
        mockedTraineeDto.setActive(true);

        when(traineeService.updateTrainers(eq("John.Doe"), anySet()))
                .thenReturn(mockedTraineeDto);

        Mockito.when(trainerService.find(101L)).thenReturn(trainer1);
        Mockito.when(trainerService.find(102L)).thenReturn(trainer2);

        Mockito.when(traineeMapperHandlerService.getGetTraineeResponseTrainer(trainer1)).thenReturn(response1);
        Mockito.when(traineeMapperHandlerService.getGetTraineeResponseTrainer(trainer2)).thenReturn(response2);

        mockMvc.perform(put("/api/v1/trainee/trainers-list")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Trainers list updated"))
                .andExpect(jsonPath("$.details.data[0].username").value("trainer1"))
                .andExpect(jsonPath("$.details.data[1].username").value("trainer2"));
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

        GetTraineeTrainingResponse response1 = new GetTraineeTrainingResponse();
        response1.setName(training1.getName());
        response1.setStartDate(training1.getStartDate());
        response1.setDuration(training1.getDuration());
        response1.setTrainingType("Strength Training");
        response1.setTrainerUsername("John.Doe");

        GetTraineeTrainingResponse response2 = new GetTraineeTrainingResponse();
        response2.setName(training2.getName());
        response2.setStartDate(training2.getStartDate());
        response2.setDuration(training2.getDuration());
        response2.setTrainingType("Cardio Session");
        response2.setTrainerUsername("John.Doe1");

        Mockito.when(traineeService.findByUsername(username)).thenReturn(new TraineeDto());
        Mockito.when(traineeService.findTrainings(any(TrainingsRequest.class))).thenReturn(trainingDtos);
        Mockito.when(traineeMapperHandlerService.getGetTraineeTrainingResponse(training1)).thenReturn(response1);
        Mockito.when(traineeMapperHandlerService.getGetTraineeTrainingResponse(training2)).thenReturn(response2);

        mockMvc.perform(get("/api/v1/trainee/trainings-list")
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
    void testNotAssignedActiveTrainers_shouldReturnOk() throws Exception {
        String traineeUsername = "john.doe";

        TrainerDto activeTrainer = new TrainerDto();
        activeTrainer.setUsername("trainer1");
        activeTrainer.setFirstName("Alice");
        activeTrainer.setLastName("Smith");
        activeTrainer.setSpecialization(1L);
        activeTrainer.setActive(true);

        TrainerDto inactiveTrainer = new TrainerDto();
        inactiveTrainer.setUsername("trainer2");
        inactiveTrainer.setFirstName("Bob");
        inactiveTrainer.setLastName("Jones");
        inactiveTrainer.setSpecialization(1L);
        inactiveTrainer.setActive(false);

        List<TrainerDto> allUnassigned = List.of(activeTrainer, inactiveTrainer);

        GetTraineeTrainerResponse expectedResponse = new GetTraineeTrainerResponse();
        expectedResponse.setUsername("trainer1");
        expectedResponse.setFirstName("Alice");
        expectedResponse.setLastName("Smith");
        expectedResponse.setSpecialization("Cardio");

        Mockito.when(traineeService.findUnassignedTrainers(traineeUsername)).thenReturn(allUnassigned);
        Mockito.when(traineeMapperHandlerService.getGetTraineeResponseTrainer(activeTrainer)).thenReturn(expectedResponse);

        mockMvc.perform(get("/api/v1/trainee/not-assigned-active-trainers")
                        .param("username", traineeUsername))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Not assigned trainers list collected"))
                .andExpect(jsonPath("$.details.data[0].username").value("trainer1"))
                .andExpect(jsonPath("$.details.data[0].firstName").value("Alice"))
                .andExpect(jsonPath("$.details.data[0].lastName").value("Smith"))
                .andExpect(jsonPath("$.details.data[0].specialization").value("Cardio"));
    }

    @Test
    void testToggleActiveness_shouldReturnOkAndUpdateStatus() throws Exception {
        String username = "John.Doe";

        TraineeDto updatedTrainee = new TraineeDto();
        updatedTrainee.setId(1L);
        updatedTrainee.setUsername(username);
        updatedTrainee.setActive(true);

        Mockito.when(traineeService.toggleActive(username)).thenReturn(updatedTrainee);

        mockMvc.perform(patch("/api/v1/trainee/activeness")
                        .param("username", username))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Activeness status was changed to true"))
                .andExpect(jsonPath("$.details.data").doesNotExist());
    }

    @Test
    void testToggleActiveness_fromTrueToFalse_shouldReturnOkAndUpdateStatus() throws Exception {
        String username = "John.Doe";

        TraineeDto updatedTrainee = new TraineeDto();
        updatedTrainee.setId(1L);
        updatedTrainee.setUsername(username);
        updatedTrainee.setActive(false);

        Mockito.when(traineeService.toggleActive(username)).thenReturn(updatedTrainee);

        mockMvc.perform(patch("/api/v1/trainee/activeness")
                        .param("username", username))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Activeness status was changed to false"))
                .andExpect(jsonPath("$.details.data").doesNotExist());
    }
}

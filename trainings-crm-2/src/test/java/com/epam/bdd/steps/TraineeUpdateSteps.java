package com.epam.bdd.steps;

import com.epam.bdd.steps.helpers.CastHelper;
import com.epam.module.dto.*;
import com.epam.storage.TraineeRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.java.en.And;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.EntityExchangeResult;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.time.LocalDate;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class TraineeUpdateSteps {
    @Autowired
    private WebTestClient webTestClient;

    @Autowired
    private TraineeRepository traineeRepository;

    @Autowired
    private StepState state;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CastHelper castHelper;

    private EntityExchangeResult<?> lastResponse;

    private TraineeCreateRequest lastTraineeCreateRequest;
    private UserCreateResponse lastUserCreateResponse;

    @When("I update existing trainee via REST being authorized with valid={word} values")
    public void deleteExistingTrainee(String validWord) {
        boolean valid = Boolean.parseBoolean(validWord);

        // create trainee
        TraineeCreateRequest traineeCreateRequest = new TraineeCreateRequest();
        traineeCreateRequest.setFirstName("John");
        traineeCreateRequest.setLastName("Doe");
        traineeCreateRequest.setAddress("abc");
        traineeCreateRequest.setDateOfBirth(LocalDate.of(2000, 1, 2));

        lastTraineeCreateRequest = traineeCreateRequest;

        lastResponse = webTestClient.post().uri("/api/v1/trainee/registration")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(traineeCreateRequest)
                .exchange()
                .expectStatus().isCreated()
                .expectBody().returnResult();

        state.setLastResponse(lastResponse);

        ApiResponse responseBody = castHelper.bodyAs(lastResponse, ApiResponse.class);

        UserCreateResponse userCreateResponse = objectMapper.convertValue(
                responseBody.getDetails().get("data"),
                UserCreateResponse.class
        );

        lastUserCreateResponse = userCreateResponse;

        // get jwt
        EntityExchangeResult<ApiResponse> result = webTestClient.get()
                .uri(uriBuilder -> uriBuilder.path("/api/v1/auth")
                        .queryParam("username",
                                userCreateResponse.getUsername())
                        .queryParam("password",
                                userCreateResponse.getPassword()).build())
                .exchange()
                .expectStatus().isOk()
                .expectBody(ApiResponse.class)
                .returnResult();

        ApiResponse apiResponse = result.getResponseBody();
        assertThat(apiResponse).isNotNull();

        Map<String, String> tokenData = objectMapper.convertValue(
                apiResponse.getDetails().get("data"),
                Map.class
        );

        String jwt = tokenData.get("token");

        // update trainee
        TraineeUpdateRequest traineeUpdateRequest = new TraineeUpdateRequest();
        traineeUpdateRequest.setFirstName("Jack");
        traineeUpdateRequest.setLastName("Sparrow");
        traineeUpdateRequest.setAddress("addr");
        traineeUpdateRequest.setDateOfBirth(LocalDate.of(2001, 2, 3));
        traineeUpdateRequest.setActive(true);

        if (valid) {
            traineeUpdateRequest.setUsername(userCreateResponse.getUsername());
        }

        lastResponse = webTestClient.put().uri(uriBuilder -> uriBuilder.path("/api/v1/trainee").build())
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(traineeUpdateRequest)
                .headers(h -> h.setBearerAuth(jwt)).exchange()
                .expectBody().returnResult();

        state.setLastResponse(lastResponse);
    }

    @And("there is trainee entity in DB with corresponding \\(updated) values")
    public void assertTraineeInDbUpdate() {
        ApiResponse responseBody = castHelper.bodyAs(lastResponse, ApiResponse.class);

        TraineeUpdateResponse traineeUpdateResponse = objectMapper.convertValue(
                responseBody.getDetails().get("data"),
                TraineeUpdateResponse.class
        );

        var traineeOpt = traineeRepository.findByUserUsername(traineeUpdateResponse.getUsername());
        assertThat(traineeOpt)
                .as("Trainee with username %s must exist", traineeUpdateResponse.getUsername())
                .isPresent();

        var trainee = traineeOpt.get();
        assertThat(trainee.getUser().getFirstName())
                .isEqualTo(traineeUpdateResponse.getFirstName());
        assertThat(trainee.getUser().getLastName())
                .isEqualTo(traineeUpdateResponse.getLastName());
        assertThat(trainee.getUser().isActive())
                .isEqualTo(traineeUpdateResponse.isActive());
        assertThat(trainee.getAddress())
                .isEqualTo(traineeUpdateResponse.getAddress());
        assertThat(trainee.getDateOfBirth())
                .isEqualTo(traineeUpdateResponse.getDateOfBirth());

    }

    @And("there is trainee entity in DB with corresponding \\(not updated) values")
    public void assertTraineeInDbNotUpdate() {
        ApiResponse responseBody = castHelper.bodyAs(lastResponse, ApiResponse.class);

        TraineeUpdateResponse traineeUpdateResponse = objectMapper.convertValue(
                responseBody.getDetails().get("data"),
                TraineeUpdateResponse.class
        );
        assertThat(traineeUpdateResponse).isNull();

        var traineeOpt = traineeRepository.findByUserUsername(lastUserCreateResponse.getUsername());
        assertThat(traineeOpt)
                .as("Trainee with username %s must exist", lastUserCreateResponse.getUsername())
                .isPresent();

        var trainee = traineeOpt.get();
        assertThat(trainee.getUser().getFirstName())
                .isEqualTo(lastTraineeCreateRequest.getFirstName());
        assertThat(trainee.getUser().getLastName())
                .isEqualTo(lastTraineeCreateRequest.getLastName());
        assertThat(trainee.getAddress())
                .isEqualTo(lastTraineeCreateRequest.getAddress());
        assertThat(trainee.getDateOfBirth())
                .isEqualTo(lastTraineeCreateRequest.getDateOfBirth());
    }
}

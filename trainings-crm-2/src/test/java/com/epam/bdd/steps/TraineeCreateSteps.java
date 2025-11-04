package com.epam.bdd.steps;

import com.epam.bdd.steps.helpers.CastHelper;
import com.epam.module.dto.ApiResponse;
import com.epam.module.dto.GetTraineeResponse;
import com.epam.module.dto.TraineeCreateRequest;
import com.epam.module.dto.UserCreateResponse;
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

public class TraineeCreateSteps {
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

    @When("I post data to create trainee")
    public void postTraineeForCreation() {
        TraineeCreateRequest traineeCreateRequest = new TraineeCreateRequest();
        traineeCreateRequest.setFirstName("John");
        traineeCreateRequest.setLastName("Doe");
        traineeCreateRequest.setAddress("abc");
        traineeCreateRequest.setDateOfBirth(LocalDate.of(2000, 1, 2));

        this.lastTraineeCreateRequest = traineeCreateRequest;

        lastResponse = webTestClient.post().uri("/api/v1/trainee/registration")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(traineeCreateRequest)
                .exchange()
                .expectStatus().isCreated()
                .expectBody().returnResult();

        state.setLastResponse(lastResponse);
    }

    @And("there is trainee entity in DB with corresponding values")
    public void assertTraineeInDbCreation() {
        ApiResponse responseBody = castHelper.bodyAs(lastResponse, ApiResponse.class);
        UserCreateResponse userCreateResponse = objectMapper.convertValue(
                responseBody.getDetails().get("data"),
                UserCreateResponse.class
        );

        var traineeOpt = traineeRepository.findByUserUsername(userCreateResponse.getUsername());
        assertThat(traineeOpt)
                .as("Trainee with username %s must exist", userCreateResponse.getUsername())
                .isPresent();

        var trainee = traineeOpt.get();
        assertThat(trainee.getUser().getFirstName()).isEqualTo(lastTraineeCreateRequest.getFirstName());
        assertThat(trainee.getUser().getLastName()).isEqualTo(lastTraineeCreateRequest.getLastName());
        assertThat(trainee.getAddress()).isEqualTo(lastTraineeCreateRequest.getAddress());
        assertThat(trainee.getDateOfBirth()).isEqualTo(lastTraineeCreateRequest.getDateOfBirth());
    }

    @And("there is relevant trainee that can be got via REST being authorized")
    public void assertTraineeCanBeGotViaRest() {
        ApiResponse responseBody = castHelper.bodyAs(lastResponse, ApiResponse.class);

        UserCreateResponse userCreateResponse = objectMapper.convertValue(
                responseBody.getDetails().get("data"),
                UserCreateResponse.class
        );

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

        result = webTestClient.get()
                .uri(uriBuilder -> uriBuilder.path("/api/v1/trainee")
                        .queryParam("username", userCreateResponse.getUsername()).build())
                .headers(h -> h.setBearerAuth(jwt))
                .exchange()
                .expectStatus().isOk()
                .expectBody(ApiResponse.class)
                .returnResult();

        apiResponse = result.getResponseBody();
        assertThat(apiResponse).isNotNull();

        GetTraineeResponse traineeResponse = objectMapper.convertValue(
                apiResponse.getDetails().get("data"),
                GetTraineeResponse.class
        );

        assertThat(traineeResponse.getFirstName())
                .isEqualTo(lastTraineeCreateRequest.getFirstName());
        assertThat(traineeResponse.getLastName())
                .isEqualTo(lastTraineeCreateRequest.getLastName());
        assertThat(traineeResponse.getAddress())
                .isEqualTo(lastTraineeCreateRequest.getAddress());
        assertThat(traineeResponse.getDateOfBirth())
                .isEqualTo(lastTraineeCreateRequest.getDateOfBirth());

        state.setLastResponse(result);
    }
}

package com.epam.bdd.steps;

import com.epam.bdd.steps.helpers.CastHelper;
import com.epam.module.dto.*;
import com.epam.storage.TrainerRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.java.en.And;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.EntityExchangeResult;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class TrainerCreateSteps {
    @Autowired
    private WebTestClient webTestClient;

    @Autowired
    private TrainerRepository trainerRepository;

    @Autowired
    private StepState state;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CastHelper castHelper;

    private EntityExchangeResult<?> lastResponse;

    private TrainerCreateRequest lastTrainerCreateRequest;

    @When("I post data to create trainer")
    public void postTrainerForCreation() {
        TrainerCreateRequest trainerCreateRequest = new TrainerCreateRequest();
        trainerCreateRequest.setFirstName("John");
        trainerCreateRequest.setLastName("Doe");
        trainerCreateRequest.setSpecialization("Yoga");

        this.lastTrainerCreateRequest = trainerCreateRequest;

        lastResponse = webTestClient.post().uri("/api/v1/trainer/registration")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(trainerCreateRequest)
                .exchange()
                .expectStatus().isCreated()
                .expectBody().returnResult();

        state.setLastResponse(lastResponse);
    }

    @And("there is trainer entity in DB with corresponding values")
    public void assertTrainerInDbCreation() {
        ApiResponse responseBody = castHelper.bodyAs(lastResponse, ApiResponse.class);
        UserCreateResponse userCreateResponse = objectMapper.convertValue(
                responseBody.getDetails().get("data"),
                UserCreateResponse.class
        );

        var trainerOpt = trainerRepository.findByUserUsername(userCreateResponse.getUsername());
        assertThat(trainerOpt)
                .as("Trainer with username %s must exist", userCreateResponse.getUsername())
                .isPresent();

        var trainer = trainerOpt.get();
        assertThat(trainer.getUser().getFirstName()).isEqualTo(lastTrainerCreateRequest.getFirstName());
        assertThat(trainer.getUser().getLastName()).isEqualTo(lastTrainerCreateRequest.getLastName());
        assertThat(trainer.getSpecialization().getName()).isEqualTo(lastTrainerCreateRequest.getSpecialization());
    }

    @And("there is relevant trainer that can be got via REST being authorized")
    public void assertTrainerCanBeGotViaRest() {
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
                .uri(uriBuilder -> uriBuilder.path("/api/v1/trainer")
                        .queryParam("username", userCreateResponse.getUsername()).build())
                .headers(h -> h.setBearerAuth(jwt))
                .exchange()
                .expectStatus().isOk()
                .expectBody(ApiResponse.class)
                .returnResult();

        apiResponse = result.getResponseBody();
        assertThat(apiResponse).isNotNull();

        GetTrainerResponse trainerResponse = objectMapper.convertValue(
                apiResponse.getDetails().get("data"),
                GetTrainerResponse.class
        );

        assertThat(trainerResponse.getFirstName())
                .isEqualTo(lastTrainerCreateRequest.getFirstName());
        assertThat(trainerResponse.getLastName())
                .isEqualTo(lastTrainerCreateRequest.getLastName());
        assertThat(trainerResponse.getSpecialization())
                .isEqualTo(lastTrainerCreateRequest.getSpecialization());

        state.setLastResponse(result);
    }
}

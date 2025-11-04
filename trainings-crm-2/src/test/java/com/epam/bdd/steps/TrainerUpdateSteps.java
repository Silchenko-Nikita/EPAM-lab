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

public class TrainerUpdateSteps {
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
    private UserCreateResponse lastUserCreateResponse;

    @When("I update existing trainer via REST being authorized with valid={word} values")
    public void deleteExistingTrainer(String validWord) {
        boolean valid = Boolean.parseBoolean(validWord);

        // create trainer
        TrainerCreateRequest trainerCreateRequest = new TrainerCreateRequest();
        trainerCreateRequest.setFirstName("John");
        trainerCreateRequest.setLastName("Doe");
        trainerCreateRequest.setSpecialization("Yoga");

        lastTrainerCreateRequest = trainerCreateRequest;

        lastResponse = webTestClient.post().uri("/api/v1/trainer/registration")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(trainerCreateRequest)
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

        // update trainer
        TrainerUpdateRequest trainerUpdateRequest = new TrainerUpdateRequest();
        trainerUpdateRequest.setFirstName("Jack");
        trainerUpdateRequest.setLastName("Sparrow");
        trainerUpdateRequest.setSpecialization("Running");
        trainerUpdateRequest.setActive(true);

        if (valid) {
            trainerUpdateRequest.setUsername(userCreateResponse.getUsername());
        }

        lastResponse = webTestClient.put().uri(uriBuilder -> uriBuilder.path("/api/v1/trainer").build())
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(trainerUpdateRequest)
                .headers(h -> h.setBearerAuth(jwt)).exchange()
                .expectBody().returnResult();

        state.setLastResponse(lastResponse);
    }

    @And("there is trainer entity in DB with corresponding \\(updated) values")
    public void assertTrainerInDbUpdate() {
        ApiResponse responseBody = castHelper.bodyAs(lastResponse, ApiResponse.class);

        TrainerUpdateResponse trainerUpdateResponse = objectMapper.convertValue(
                responseBody.getDetails().get("data"),
                TrainerUpdateResponse.class
        );

        var trainerOpt = trainerRepository.findByUserUsername(trainerUpdateResponse.getUsername());
        assertThat(trainerOpt)
                .as("Trainer with username %s must exist", trainerUpdateResponse.getUsername())
                .isPresent();

        var trainer = trainerOpt.get();
        assertThat(trainer.getUser().getFirstName())
                .isEqualTo(trainerUpdateResponse.getFirstName());
        assertThat(trainer.getUser().getLastName())
                .isEqualTo(trainerUpdateResponse.getLastName());
        assertThat(trainer.getUser().isActive())
                .isEqualTo(trainerUpdateResponse.isActive());
        assertThat(trainer.getSpecialization().getName())
                .isEqualTo(trainerUpdateResponse.getSpecialization());
    }

    @And("there is trainer entity in DB with corresponding \\(not updated) values")
    public void assertTrainerInDbNotUpdate() {
        ApiResponse responseBody = castHelper.bodyAs(lastResponse, ApiResponse.class);

        TrainerUpdateResponse trainerUpdateResponse = objectMapper.convertValue(
                responseBody.getDetails().get("data"),
                TrainerUpdateResponse.class
        );
        assertThat(trainerUpdateResponse).isNull();

        var trainerOpt = trainerRepository.findByUserUsername(lastUserCreateResponse.getUsername());
        assertThat(trainerOpt)
                .as("Trainer with username %s must exist", lastUserCreateResponse.getUsername())
                .isPresent();

        var trainer = trainerOpt.get();
        assertThat(trainer.getUser().getFirstName())
                .isEqualTo(lastTrainerCreateRequest.getFirstName());
        assertThat(trainer.getUser().getLastName())
                .isEqualTo(lastTrainerCreateRequest.getLastName());
        assertThat(trainer.getSpecialization().getName())
                .isEqualTo(lastTrainerCreateRequest.getSpecialization());
    }
}

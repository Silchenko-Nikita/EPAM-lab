package com.epam.bdd.steps;

import com.epam.controller.dto.TrainingActionRequest;
import com.epam.security.ServiceTokenProvider;
import com.epam.storage.TrainingRepository;
import io.cucumber.java.en.And;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.EntityExchangeResult;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.time.LocalDateTime;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class TrainingActionDeleteSteps {
    @Autowired
    private WebTestClient webTestClient;

    @Autowired
    private ServiceTokenProvider tokenProvider;

    @Autowired
    private TrainingRepository trainingRepository;

    @Autowired
    private StepState state;

    private EntityExchangeResult<?> lastResponse;

    private TrainingActionRequest lastTrainingActionRequest;

    @And("a training exists for username {string} at {string} with duration {int}")
    public void seedTraining(String username, String startDatetimeIso, int duration) {
        TrainingActionRequest trainingActionRequest = new TrainingActionRequest();
        trainingActionRequest.setTrainerUsername(username);
        trainingActionRequest.setTrainerFirstName("John");
        trainingActionRequest.setTrainerLastName("Doe");
        trainingActionRequest.setTrainerActive(true);
        trainingActionRequest.setDuration(duration);
        trainingActionRequest.setStartDate(LocalDateTime.parse(startDatetimeIso));
        trainingActionRequest.setActionType(TrainingActionRequest.ActionType.ADD);

        this.lastTrainingActionRequest = trainingActionRequest;

        String jwt = tokenProvider.getToken();

        lastResponse = webTestClient.post().uri("/api/v1/training/action")
                .contentType(MediaType.APPLICATION_JSON)
                .headers(h -> h.setBearerAuth(jwt))
                .bodyValue(trainingActionRequest)
                .exchange()
                .expectBody().returnResult();

        assertThat(lastResponse.getStatus().value()).isIn(200, 201);
        assertThat(
                trainingRepository.findByStartDate(trainingActionRequest.getStartDate())
        ).as("Seed training must exist").isPresent();

        state.setLastResponse(lastResponse);
    }

    @When("I post a training action with action type {string} with valid auth token for username {string} at {string}")
    public void postDelete(String actionType, String username, String startDatetimeIso) {
        TrainingActionRequest trainingActionRequest = new TrainingActionRequest();
        trainingActionRequest.setTrainerUsername(username);
        trainingActionRequest.setTrainerFirstName("John");
        trainingActionRequest.setTrainerLastName("Doe");
        trainingActionRequest.setTrainerActive(true);
        trainingActionRequest.setDuration(90);
        trainingActionRequest.setStartDate(LocalDateTime.parse(startDatetimeIso));
        trainingActionRequest.setActionType(TrainingActionRequest.ActionType.valueOf(actionType));

        this.lastTrainingActionRequest = trainingActionRequest;

        String jwt = tokenProvider.getToken();

        lastResponse = webTestClient.post().uri("/api/v1/training/action")
                .contentType(MediaType.APPLICATION_JSON)
                .headers(h -> h.setBearerAuth(jwt))
                .bodyValue(trainingActionRequest)
                .exchange()
                .expectBody().returnResult();

        state.setLastResponse(lastResponse);
    }

    @And("training for username {string} at {string} is absent in DB")
    public void assertDeleted(String username, String startDatetimeIso) {
        var trainingOpt = trainingRepository.findByStartDate(LocalDateTime.parse(startDatetimeIso));
        assertThat(trainingOpt)
                .as("Training at %s must not exist", startDatetimeIso)
                .isNotPresent();
    }
}

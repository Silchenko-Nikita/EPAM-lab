package com.epam.bdd.steps;

import com.epam.controller.dto.ApiResponse;
import com.epam.controller.dto.TrainerTrainingsDurationSummary;
import com.epam.controller.dto.TrainingActionRequest;
import com.epam.security.ServiceTokenProvider;
import com.epam.storage.TrainerRepository;
import com.epam.storage.TrainerTrainingSummaryRepository;
import com.epam.storage.TrainingRepository;
import io.cucumber.java.en.And;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.EntityExchangeResult;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

public class TrainingActionAddSteps {
    @Autowired
    private WebTestClient webTestClient;

    @Autowired
    private ServiceTokenProvider tokenProvider;

    @Autowired
    private TrainingRepository trainingRepository;

    @Autowired
    private TrainerRepository trainerRepository;

    @Autowired
    private TrainerTrainingSummaryRepository trainerTrainingSummaryRepository;

    @Autowired
    private StepState state;

    private EntityExchangeResult<?> lastResponse;

    private TrainingActionRequest lastTrainingActionRequest;

    @When("I post a training action with action type {string} with valid auth token")
    public void postTrainingAction_add(String actionType) {
        TrainingActionRequest trainingActionRequest = new TrainingActionRequest();
        trainingActionRequest.setTrainerUsername("John.Doe");
        trainingActionRequest.setTrainerFirstName("John");
        trainingActionRequest.setTrainerLastName("Doe");
        trainingActionRequest.setTrainerActive(true);
        trainingActionRequest.setDuration(90);
        trainingActionRequest.setStartDate(LocalDateTime.of(2025, 10, 3, 12, 0));
        trainingActionRequest.setActionType(TrainingActionRequest.ActionType.valueOf(actionType));

        this.lastTrainingActionRequest = trainingActionRequest;

        String jwt = tokenProvider.getToken();

        lastResponse = webTestClient.post().uri("/api/v1/training/action")
                .contentType(MediaType.APPLICATION_JSON)
                .headers(h -> h.setBearerAuth(jwt))
                .bodyValue(trainingActionRequest)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(ApiResponse.class).returnResult();

        state.setLastResponse(lastResponse);
    }

    @And("there are training and trainer entities in DB with corresponding values")
    public void assertTrainingAndTrainerInDbCreation() {
        var trainerOpt = trainerRepository.findByUsername(lastTrainingActionRequest.getTrainerUsername());
        assertThat(trainerOpt)
                .as("Trainer with username %s must exist", lastTrainingActionRequest.getTrainerUsername())
                .isPresent();

        var trainer = trainerOpt.get();
        assertThat(trainer.getFirstName()).isEqualTo(lastTrainingActionRequest.getTrainerFirstName());
        assertThat(trainer.getLastName()).isEqualTo(lastTrainingActionRequest.getTrainerLastName());
        assertThat(trainer.isActive()).isEqualTo(lastTrainingActionRequest.isTrainerActive());

        var trainingOpt = trainingRepository.findByStartDate(lastTrainingActionRequest.getStartDate());
        assertThat(trainingOpt)
                .as("Training at %s must exist", lastTrainingActionRequest.getStartDate())
                .isPresent();

        var training = trainingOpt.get();
        assertThat(training.getDuration()).isEqualTo(lastTrainingActionRequest.getDuration());
        assertThat(training.getTrainer())
                .as("Training must reference the same trainer")
                .isNotNull();
        assertThat(training.getTrainer().getId()).isEqualTo(trainer.getId());
        assertThat(training.getTrainer().getUsername()).isEqualTo(trainer.getUsername());
    }

    @When("I post a training action with action type {string} with invalid auth token")
    public void postTrainingAction_add_invalid_token(String actionType) {
        TrainingActionRequest trainingActionRequest = new TrainingActionRequest();
        trainingActionRequest.setTrainerUsername("John.Doe");
        trainingActionRequest.setTrainerFirstName("John");
        trainingActionRequest.setTrainerLastName("Doe");
        trainingActionRequest.setTrainerActive(true);
        trainingActionRequest.setDuration(90);
        trainingActionRequest.setStartDate(LocalDateTime.of(2025, 10, 3, 12, 0));
        trainingActionRequest.setActionType(TrainingActionRequest.ActionType.valueOf(actionType));

        this.lastTrainingActionRequest = trainingActionRequest;

        String jwt = "invalid";

        lastResponse = webTestClient.post().uri("/api/v1/training/action")
                .contentType(MediaType.APPLICATION_JSON)
                .headers(h -> h.setBearerAuth(jwt))
                .bodyValue(trainingActionRequest)
                .exchange()
                .expectBody().returnResult();

        state.setLastResponse(lastResponse);
    }

    @And("there are no training and trainer entities in DB")
    public void assertTrainingAndTrainerInDbNotCreated() {
        var trainerOpt = trainerRepository.findByUsername(lastTrainingActionRequest.getTrainerUsername());
        assertThat(trainerOpt)
                .as("Trainer with username %s must not exist", lastTrainingActionRequest.getTrainerUsername())
                .isNotPresent();

        var trainingOpt = trainingRepository.findByStartDate(lastTrainingActionRequest.getStartDate());
        assertThat(trainingOpt)
                .as("Training at %s must not exist", lastTrainingActionRequest.getStartDate())
                .isNotPresent();
    }

    @And("there is relevant training duration statistics for the trainer can be got via REST")
    public void assertRelevantTrainingDurationStatisticsForTheTrainer() {
        String jwt = tokenProvider.getToken();

        EntityExchangeResult<TrainerTrainingsDurationSummary> result = webTestClient.get()
                .uri(uriBuilder -> uriBuilder.path("/api/v1/trainer/trainings-duration-summary")
                        .queryParam("username", "John.Doe").build())
                .headers(h -> h.setBearerAuth(jwt))
                .exchange()
                .expectStatus().isOk()
                .expectBody(TrainerTrainingsDurationSummary.class)
                .returnResult();

        TrainerTrainingsDurationSummary dto = result.getResponseBody();
        assertThat(dto).isNotNull();
        assertThat(dto.getTrainerUsername()).isEqualTo("John.Doe");
        assertThat(dto.getTrainerFirstName()).isEqualTo("John");
        assertThat(dto.getTrainerLastName()).isEqualTo("Doe");
        assertThat(dto.getDurationsByYearsAndMonths().get("2025").get("10")).isEqualTo(90);

        state.setLastResponse(result);
    }
}

package com.epam.bdd.steps;

import com.epam.bdd.steps.helpers.CastHelper;
import com.epam.module.dto.*;
import com.epam.security.auth.ServiceTokenProvider;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.java.en.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.EntityExchangeResult;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

public class CrossServiceSteps {
    @Autowired
    private WebTestClient webTestClient;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CastHelper castHelper;

    @Autowired
    private ServiceTokenProvider serviceTokenProvider;

    private EntityExchangeResult<?> lastResponse;

    private final WebClient aggregatorMs = WebClient.builder()
            .baseUrl(System.getProperty(
                    "aggregator-ms.baseUrl",
                    "http://localhost:" + Integer.getInteger("aggregator-ms.port", 8083)
            ))
            .build();

    private String trainerUsername;

    @When("I add training to crm")
    public void sendAdd() {
        var trainerCreateRequest = new TrainerCreateRequest();
        trainerCreateRequest.setFirstName("John");
        trainerCreateRequest.setLastName("Doe");
        trainerCreateRequest.setSpecialization("Yoga");

        lastResponse = webTestClient.post().uri("/api/v1/trainer/registration")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(trainerCreateRequest)
                .exchange()
                .expectStatus().isCreated()
                .expectBody().returnResult();

        ApiResponse responseBody = castHelper.bodyAs(lastResponse, ApiResponse.class);
        UserCreateResponse trainerCreateResponse = objectMapper.convertValue(
                responseBody.getDetails().get("data"), UserCreateResponse.class);
        trainerUsername = trainerCreateResponse.getUsername();

        var traineeCreateRequest = new TraineeCreateRequest();
        traineeCreateRequest.setFirstName("Jack");
        traineeCreateRequest.setLastName("Sparrow");
        traineeCreateRequest.setAddress("abc");
        traineeCreateRequest.setDateOfBirth(LocalDate.of(2000, 1, 2));

        lastResponse = webTestClient.post().uri("/api/v1/trainee/registration")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(traineeCreateRequest)
                .exchange()
                .expectStatus().isCreated()
                .expectBody().returnResult();

        responseBody = castHelper.bodyAs(lastResponse, ApiResponse.class);
        UserCreateResponse traineeCreateResponse = objectMapper.convertValue(
                responseBody.getDetails().get("data"), UserCreateResponse.class);

        EntityExchangeResult<ApiResponse> loginResult = webTestClient.get()
                .uri(uriBuilder -> uriBuilder.path("/api/v1/auth")
                        .queryParam("username", trainerCreateResponse.getUsername())
                        .queryParam("password", trainerCreateResponse.getPassword())
                        .build())
                .exchange()
                .expectStatus().isOk()
                .expectBody(ApiResponse.class)
                .returnResult();

        ApiResponse loginBody = loginResult.getResponseBody();
        assertThat(loginBody).isNotNull();

        @SuppressWarnings("unchecked")
        Map<String, String> tokenData = objectMapper.convertValue(
                loginBody.getDetails().get("data"), Map.class);
        String jwt = tokenData.get("token");

        var trainingCreateRequest = new TrainingCreateRequest();
        trainingCreateRequest.setTrainingType("Yoga");
        trainingCreateRequest.setName("Name1");
        trainingCreateRequest.setDuration(60);
        trainingCreateRequest.setStartDate(LocalDateTime.of(2015, 10, 6, 10, 0));
        trainingCreateRequest.setTrainerUsername(trainerCreateResponse.getUsername());
        trainingCreateRequest.setTraineeUsername(traineeCreateResponse.getUsername());

        webTestClient.post().uri("/api/v1/training")
                .contentType(MediaType.APPLICATION_JSON)
                .headers(h -> h.setBearerAuth(jwt))
                .bodyValue(trainingCreateRequest)
                .exchange()
                .expectStatus().isCreated();
    }

    @Then("training eventually appears in aggregator")
    public void verifyInMs2() {
        String expectedUsername = (trainerUsername != null) ? trainerUsername : "John.Doe";

        String jwt = serviceTokenProvider.getToken();

        await().atMost(Duration.ofSeconds(15)).pollInterval(Duration.ofMillis(250))
                .untilAsserted(() -> {
                    var resp = aggregatorMs.get()
                            .uri(uri -> uri.path("/api/v1/trainer/trainings-duration-summary")
                                    .queryParam("username", expectedUsername)
                                    .build())
                            .headers(h -> h.setBearerAuth(jwt))
                            .retrieve()
                            .toEntity(String.class)
                            .block();

                    assertThat(resp).isNotNull();
                    assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
                    assertThat(resp.getBody()).contains("\"trainerUsername\":\"" + expectedUsername + "\"");
                });
    }
}

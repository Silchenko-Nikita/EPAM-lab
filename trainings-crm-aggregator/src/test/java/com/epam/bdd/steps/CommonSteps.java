package com.epam.bdd.steps;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import lombok.AllArgsConstructor;
import org.assertj.core.api.Assertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

@AllArgsConstructor
public class CommonSteps {
    private final JdbcTemplate jdbc;

    @Autowired
    private StepState state;

    @Given("Tables are cleaned")
    @Transactional
    public void truncate() {
        jdbc.execute("SET REFERENTIAL_INTEGRITY FALSE");
        jdbc.execute("TRUNCATE TABLE TRAINER");
        jdbc.execute("TRUNCATE TABLE TRAINING");
        jdbc.execute("SET REFERENTIAL_INTEGRITY TRUE");
    }

    @Then("I get {int} response status code")
    public void assertStatus(int code) {
        var resp = state.getLastResponse();
        Assertions.assertThat(resp)
                .as("StepState.lastResponse is not set in a previous step")
                .isNotNull();
        Assertions.assertThat(resp.getStatus().value()).isEqualTo(code);
    }
}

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
        jdbc.execute("TRUNCATE TABLE training_type");
        jdbc.execute("TRUNCATE TABLE app_user");
        jdbc.execute("TRUNCATE TABLE trainee");
        jdbc.execute("TRUNCATE TABLE trainer");
        jdbc.execute("TRUNCATE TABLE trainee_trainer");
        jdbc.execute("TRUNCATE TABLE training");
        jdbc.execute("SET REFERENTIAL_INTEGRITY TRUE");
        jdbc.execute("INSERT INTO training_type (name) VALUES ('Yoga'), ('Strength Training'), ('Running');");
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

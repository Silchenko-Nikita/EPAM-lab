package com.epam.bdd.steps;

import io.cucumber.spring.ScenarioScope;
import org.springframework.stereotype.Component;
import org.springframework.test.web.reactive.server.EntityExchangeResult;

@Component
@ScenarioScope
public class StepState {
    private EntityExchangeResult<?> lastResponse;

    public EntityExchangeResult<?> getLastResponse() {
        return lastResponse;
    }

    public void setLastResponse(EntityExchangeResult<?> lastResponse) {
        this.lastResponse = lastResponse;
    }
}

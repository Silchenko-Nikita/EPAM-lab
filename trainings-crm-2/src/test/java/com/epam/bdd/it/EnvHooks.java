package com.epam.bdd.it;

import io.cucumber.java.Before;
import org.junit.jupiter.api.Assumptions;
import org.springframework.web.reactive.function.client.WebClient;

public class EnvHooks {
    private final WebClient aggregatorMs;

    public EnvHooks() {
        int port = Integer.getInteger("aggregator-ms.port", 8083);
        String baseUrl = System.getProperty("aggregator-ms.baseUrl", "http://localhost:" + port);
        this.aggregatorMs = WebClient.builder().baseUrl(baseUrl).build();
    }

    @Before(value = "@it", order = 1)
    public void clean() {
        try {
            aggregatorMs.post().uri("/internal/test/cleanup-db")
                    .retrieve().toBodilessEntity().block();
            aggregatorMs.post().uri("/internal/test/cleanup-queues")
                    .retrieve().toBodilessEntity().block();
        } catch (Exception e) {
            Assumptions.assumeTrue(false, "Skip: aggregator-ms cleanup unavailable: " + e.getMessage());
        }
    }
}

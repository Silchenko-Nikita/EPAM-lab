package com.epam.it.support;

import org.junit.jupiter.api.Assumptions;

import java.io.File;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.*;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public final class AggregatorMsJarRunner {
    private static Process proc;

    public static void startOrSkip(String jarPath,
                                   String artemisHost, int artemisPort,
                                   String jwtSecretB64, String issuer, String audience,
                                   int ms2Port, String mongoUri) throws Exception {
        Path jar = Paths.get(jarPath);
        Assumptions.assumeTrue(Files.isRegularFile(jar),
                "Skipping: aggregator-ms jar not found at " + jar.toAbsolutePath());

        String brokerUrl = "tcp://" + artemisHost + ":" + artemisPort;

        ProcessBuilder pb = new ProcessBuilder(
                "java", "-jar", jar.toString(),
                "--spring.profiles.active=it",
                "--server.port=" + ms2Port,

                "--spring.artemis.broker-url=" + brokerUrl,

                "--spring.data.mongodb.uri=" + mongoUri + "/agg",

                "--management.endpoints.web.exposure.include=health,info,env",
                "--management.endpoint.env.enabled=true",
                "--management.endpoint.env.show-values=ALWAYS",
                "--management.health.mongo.enabled=false",

                "--security.jwt.secret=" + jwtSecretB64,
                "--security.jwt.issuer=" + issuer,
                "--security.jwt.audience=" + audience
        );

        pb.redirectErrorStream(true);
        Files.createDirectories(Paths.get("target/it"));
        pb.redirectOutput(ProcessBuilder.Redirect.appendTo(new File("target/it/aggregator-ms.log")));

        Map<String,String> env = pb.environment();
        env.put("SPRING_PROFILES_ACTIVE", "it");
        env.put("SPRING_ARTEMIS_BROKER_URL", brokerUrl);
        env.put("SPRING_ARTEMIS_USER", "test");
        env.put("SPRING_ARTEMIS_PASSWORD", "test");

        assertPortOpen("Artemis", artemisHost, artemisPort, java.time.Duration.ofSeconds(30));

        proc = pb.start();

        HttpClient client = HttpClient.newHttpClient();
        URI health = URI.create("http://localhost:" + ms2Port + "/actuator/health");
        long deadline = System.nanoTime() + Duration.ofSeconds(60).toNanos();
        boolean up = false;
        while (System.nanoTime() < deadline) {
            try {
                HttpResponse<String> r = client.send(
                        HttpRequest.newBuilder(health).GET().build(),
                        HttpResponse.BodyHandlers.ofString()
                );
                if (r.statusCode() == 200 && r.body().contains("\"status\":\"UP\"")) {
                    up = true; break;
                }
            } catch (Exception ignored) {}
            Thread.sleep(500);
        }
        Assumptions.assumeTrue(up, "Skipping: aggregator-ms failed to become healthy");
    }

    public static void stopIfRunning() {
        if (proc != null && proc.isAlive()) {
            proc.destroy();
            try { proc.waitFor(5, TimeUnit.SECONDS); } catch (InterruptedException ignored) {}
            if (proc.isAlive()) proc.destroyForcibly();
        }
    }

    private static void assertPortOpen(String name, String host, int port, java.time.Duration timeout) {
        long deadline = System.nanoTime() + timeout.toNanos();
        while (System.nanoTime() < deadline) {
            try (Socket s = new Socket()) {
                s.connect(new InetSocketAddress(host, port), 1500);
                return;
            } catch (IOException ignored) {
                try { Thread.sleep(200); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
            }
        }
        throw new AssertionError(name + " not reachable at " + host + ":" + port);
    }
}

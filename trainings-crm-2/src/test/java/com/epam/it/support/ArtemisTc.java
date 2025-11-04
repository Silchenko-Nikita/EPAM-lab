package com.epam.it.support;

import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.utility.DockerImageName;

public final class ArtemisTc {
    public final GenericContainer<?> c;

    public ArtemisTc() {
        c = new GenericContainer<>(DockerImageName.parse("apache/activemq-artemis:2.33.0"))
                .withEnv("ARTEMIS_USER", "test")
                .withEnv("ARTEMIS_PASSWORD", "test")
                .withExposedPorts(61616)
                .waitingFor(Wait
                        .forListeningPort()
                        .withStartupTimeout(java.time.Duration.ofSeconds(90)));
        c.start();

        waitPortOpen(c.getHost(), c.getMappedPort(61616), java.time.Duration.ofSeconds(30));
    }

    public String host() { return c.getHost(); }
    public int port()    { return c.getMappedPort(61616); }
    public void stop()   { c.stop(); }

    private static void waitPortOpen(String host, int port, java.time.Duration timeout) {
        long deadline = System.nanoTime() + timeout.toNanos();
        while (System.nanoTime() < deadline) {
            try (var s = new java.net.Socket()) {
                s.connect(new java.net.InetSocketAddress(host, port), 1200);
                return;
            } catch (Exception ignored) { try { Thread.sleep(200); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); } }
        }
        throw new AssertionError("Artemis not reachable at " + host + ":" + port);
    }
}

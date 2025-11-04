package com.epam.monitoring.health;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

@Component
public class HeapMemoryHealthIndicator implements HealthIndicator {
    private static final long THRESHOLD = 100 * 1024 * 1024;

    @Override
    public Health health() {
        long freeMemory = Runtime.getRuntime().freeMemory();
        if (freeMemory > THRESHOLD) {
            return Health.up().withDetail("freeHeapMemory", freeMemory).build();
        } else {
            return Health.down().withDetail("freeHeapMemory", freeMemory).build();
        }
    }
}

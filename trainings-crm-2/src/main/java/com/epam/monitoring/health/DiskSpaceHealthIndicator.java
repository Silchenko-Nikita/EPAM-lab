package com.epam.monitoring.health;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

@Component
public class DiskSpaceHealthIndicator implements HealthIndicator {
    private static final long THRESHOLD = 100 * 1024 * 1024;

    @Override
    public Health health() {
        long freeDiskSpace = new java.io.File("/").getFreeSpace();
        if (freeDiskSpace > THRESHOLD) {
            return Health.up().withDetail("freeSpace", freeDiskSpace).build();
        } else {
            return Health.down().withDetail("freeSpace", freeDiskSpace).build();
        }
    }
}

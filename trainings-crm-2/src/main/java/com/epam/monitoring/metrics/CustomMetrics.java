package com.epam.monitoring.metrics;

import io.micrometer.core.instrument.MeterRegistry;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.io.File;
import java.util.function.Supplier;

@Component
@RequiredArgsConstructor
public class CustomMetrics {
    private final MeterRegistry meterRegistry;
    private final File root = new File("/");

    @PostConstruct
    public void init() {
        meterRegistry.gauge("custom.free.disk.space.bytes", root, file -> (double) file.getFreeSpace());
    }

    public void incrementLoginCounter() {
        meterRegistry.counter("custom.user.logins").increment();
    }

    public void recordCustomTimer(long nanoseconds) {
        meterRegistry.timer("custom.processing.time")
                .record(nanoseconds, java.util.concurrent.TimeUnit.NANOSECONDS);
    }
}

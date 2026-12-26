package com.example.demo.model;

import java.time.Instant;

public record HealthResponse(
        String status,
        String application,
        boolean appStarted,
        Instant startedAt,
        long uptimeSeconds,
        Instant timestamp,
        DatabaseStatus database
) {
    public record DatabaseStatus(
            String status,
            boolean connected,
            String name,
            String product,
            String version,
            long responseTimeMs,
            String error
    ) {
    }
}

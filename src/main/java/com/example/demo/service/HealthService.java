package com.example.demo.service;

import com.example.demo.infra.DatabaseHealthChecker;
import com.example.demo.model.HealthResponse;
import com.example.demo.model.HealthResponse.DatabaseStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class HealthService {

    private final DatabaseHealthChecker databaseHealthChecker;
    private final Instant startedAt = Instant.now();

    @Value("${spring.application.name:demo}")
    private String applicationName;

    public HealthResponse checkHealth() {
        Instant now = Instant.now();
        DatabaseStatus dbStatus = databaseHealthChecker.check();
        String overallStatus = dbStatus.connected() ? "UP" : "DOWN";
        long uptimeSeconds = Duration.between(startedAt, now).getSeconds();

        return new HealthResponse(
                overallStatus,
                applicationName,
                true,
                startedAt,
                uptimeSeconds,
                now,
                dbStatus
        );
    }
}

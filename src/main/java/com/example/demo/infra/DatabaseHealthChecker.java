package com.example.demo.infra;

import com.example.demo.model.HealthResponse.DatabaseStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.Statement;

@Slf4j
@Component
@RequiredArgsConstructor
public class DatabaseHealthChecker {

    private final DataSource dataSource;

    public DatabaseStatus check() {
        long startNanos = System.nanoTime();
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("SELECT 1")) {

            long responseTimeMs = (System.nanoTime() - startNanos) / 1_000_000;
            boolean valid = resultSet.next() && resultSet.getInt(1) == 1;

            if (!valid) {
                return new DatabaseStatus("DOWN", false, null, null, null, responseTimeMs, "Validation query failed");
            }

            DatabaseMetaData metaData = connection.getMetaData();
            return new DatabaseStatus(
                    "UP",
                    true,
                    connection.getCatalog(),
                    metaData.getDatabaseProductName(),
                    metaData.getDatabaseProductVersion(),
                    responseTimeMs,
                    null
            );
        } catch (Exception ex) {
            long responseTimeMs = (System.nanoTime() - startNanos) / 1_000_000;
            log.error("Database health check failed: {}", ex.getMessage());
            return new DatabaseStatus("DOWN", false, null, null, null, responseTimeMs, ex.getMessage());
        }
    }
}

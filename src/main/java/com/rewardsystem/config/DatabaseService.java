package com.rewardsystem.config;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

@Component
public class DatabaseService implements HealthIndicator {
    private final String DATABASE_SERVICE = "database service";
    private final DataSource dataSource;

    public DatabaseService(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Health health() {
        try {
            Connection connection = dataSource.getConnection();

            if (isConnectionValid(connection)) {
                return Health.up().withDetail(DATABASE_SERVICE, "Service is running")
                        .withDetail("database", connection.getMetaData().getDatabaseProductName())
                        .withDetail("url", connection.getMetaData().getURL())
                        .withDetail("version", connection.getMetaData().getDatabaseProductVersion())
                        .build();
            }
            return Health.down().withDetail(DATABASE_SERVICE, "Service is not available")
                    .withDetail("error", "Connection validation failed")
                    .build();
        } catch (SQLException e) {
            return Health.down()
                    .withDetail(DATABASE_SERVICE, "Service not available")
                    .withDetail("error", e.getMessage())
                    .build();
        }
    }

    private boolean isConnectionValid(Connection connection) throws SQLException {
        return connection.isValid(5);
    }
}

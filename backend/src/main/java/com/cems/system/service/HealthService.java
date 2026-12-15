package com.cems.system.service;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class HealthService {
    private static final Logger log = LoggerFactory.getLogger(HealthService.class);
    private final JdbcTemplate jdbcTemplate;
    public HealthService(JdbcTemplate jdbcTemplate) { this.jdbcTemplate = jdbcTemplate; }

    public boolean isDatabaseReady() {
        try {
            Boolean ready = jdbcTemplate.execute((ConnectionCallback<Boolean>) connection -> {
                try (Statement statement = connection.createStatement()) {
                    statement.setQueryTimeout(2);
                    try (ResultSet rs = statement.executeQuery("SELECT 1")) {
                        return rs.next() && rs.getInt(1) == 1;
                    }
                }
            });
            return Boolean.TRUE.equals(ready);
        } catch (DataAccessException ex) {
            Throwable cause = ex.getMostSpecificCause();
            String state = cause instanceof SQLException sql ? sql.getSQLState() : null;
            String safeState = state != null && state.matches("[A-Z0-9]{5}") ? state : "unknown";
            log.warn("Database probe failed traceId={} exceptionType={} sqlState={}",
                    UUID.randomUUID(), cause.getClass().getSimpleName(), safeState);
            return false;
        }
    }
}

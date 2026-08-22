package com.chiletedevpath.comidaperucha.controller;

import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Controlador básico para verificar que la API está levantando correctamente.
 * Este endpoint no consulta la base de datos todavía.
 * Solo confirma que Spring Boot inició y puede responder peticiones HTTP.
 */
@RestController
public class HealthController {

    private final JdbcTemplate jdbcTemplate;

    public HealthController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Endpoint de prueba:
     * GET http://localhost:8080/api/health
     */
    @GetMapping("/api/health")
    public Map<String, Object> health() {
        return Map.of(
                "status", "OK",
                "service", "comidaperucha-backend-api",
                "timestamp", LocalDateTime.now()
        );
    }

    @GetMapping("/api/health/readiness")
    public ResponseEntity<Map<String, Object>> readiness() {
        try {
            jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            return ResponseEntity.ok(Map.of(
                    "status", "READY",
                    "database", "AVAILABLE",
                    "timestamp", LocalDateTime.now()
            ));
        } catch (DataAccessException exception) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of(
                    "status", "NOT_READY",
                    "database", "UNAVAILABLE",
                    "timestamp", LocalDateTime.now()
            ));
        }
    }
}

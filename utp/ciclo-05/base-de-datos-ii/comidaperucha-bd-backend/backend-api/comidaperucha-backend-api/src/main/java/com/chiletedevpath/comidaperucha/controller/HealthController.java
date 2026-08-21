package com.chiletedevpath.comidaperucha.controller;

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
}

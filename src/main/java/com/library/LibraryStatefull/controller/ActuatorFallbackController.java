package com.library.LibraryStatefull.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.actuate.health.HealthComponent;
import org.springframework.boot.actuate.health.HealthEndpoint;
import org.springframework.boot.actuate.info.InfoEndpoint;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.HashMap;
import java.util.Map;

@RestController
public class ActuatorFallbackController {

    @Autowired(required = false)
    private HealthEndpoint healthEndpoint;

    @Autowired(required = false)
    private InfoEndpoint infoEndpoint;

    @GetMapping("/actuator/health")
    public ResponseEntity<?> health() {
        if (healthEndpoint != null) {
            HealthComponent health = healthEndpoint.health();
            return ResponseEntity.ok(health);
        }

        // Fallback если Actuator не доступен
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("timestamp", java.time.LocalDateTime.now());
        return ResponseEntity.ok(health);
    }

    @GetMapping("/actuator/info")
    public ResponseEntity<?> info() {
        if (infoEndpoint != null) {
            Object info = infoEndpoint.info();
            return ResponseEntity.ok(info);
        }

        // Fallback если Actuator не доступен
        Map<String, Object> info = new HashMap<>();
        info.put("app", Map.of(
                "name", "Library Stateful Service",
                "version", "1.0.0",
                "description", "Stateful сервис для бронирования книг"
        ));
        info.put("timestamp", java.time.LocalDateTime.now());
        return ResponseEntity.ok(info);
    }

    @GetMapping("/actuator")
    public ResponseEntity<?> actuator() {
        Map<String, Object> links = new HashMap<>();
        links.put("_links", Map.of(
                "self", Map.of("href", "/actuator", "templated", false),
                "health", Map.of("href", "/actuator/health", "templated", false),
                "info", Map.of("href", "/actuator/info", "templated", false),
                "metrics", Map.of("href", "/actuator/metrics", "templated", false)
        ));
        return ResponseEntity.ok(links);
    }
}
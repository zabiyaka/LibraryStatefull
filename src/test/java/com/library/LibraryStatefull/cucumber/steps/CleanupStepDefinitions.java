package com.library.LibraryStatefull.cucumber.steps;

import io.cucumber.java.After;
import io.cucumber.java.BeforeAll;
import io.cucumber.java.Scenario;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;

@Slf4j
public class CleanupStepDefinitions {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public CleanupStepDefinitions(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @BeforeAll
    public static void beforeAll() {
        log.info("=== Starting Cucumber Test Suite ===");
    }

    @After(order = 100) // Выполняется последним
    public void afterScenario(Scenario scenario) {
        if (scenario.isFailed()) {
            log.error("Scenario FAILED: {}", scenario.getName());
            // Можно добавить скриншоты или дополнительную логику
        } else {
            log.info("Scenario PASSED: {}", scenario.getName());
        }

        // Очистка Kafka топиков (опционально)
        cleanupKafka();
    }

    private void cleanupKafka() {
        try {
            kafkaTemplate.send("library-booking-events", "cleanup", "test cleanup");
            log.debug("Kafka cleanup message sent");
        } catch (Exception e) {
            log.warn("Failed to cleanup Kafka: {}", e.getMessage());
        }
    }
}
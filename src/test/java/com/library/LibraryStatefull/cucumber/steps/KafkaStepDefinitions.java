package com.library.LibraryStatefull.cucumber.steps;

import com.library.LibraryStatefull.cucumber.CucumberSpringConfiguration;
import io.cucumber.java.en.Then;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import java.time.Duration;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Шаги для тестирования Kafka событий (опционально).
 */
@Slf4j
public class KafkaStepDefinitions extends CucumberSpringConfiguration {

    @Then("должно быть опубликовано событие в Kafka о бронировании книги с ISBN {string}")
    public void thenKafkaEventShouldBePublished(String expectedIsbn) {
        log.info("Checking for Kafka event for ISBN: {}", expectedIsbn);

        // Создаем потребителя Kafka
        Map<String, Object> consumerProps = new HashMap<>();
        consumerProps.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, "localhost:9092");
        consumerProps.put(ConsumerConfig.GROUP_ID_CONFIG, "test-consumer-" + System.currentTimeMillis());
        consumerProps.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        consumerProps.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        consumerProps.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, JsonDeserializer.class);
        consumerProps.put(JsonDeserializer.TRUSTED_PACKAGES, "*");

        ConsumerFactory<String, Map> consumerFactory =
                new DefaultKafkaConsumerFactory<>(consumerProps);

        try (Consumer<String, Map> consumer = consumerFactory.createConsumer()) {
            consumer.subscribe(Collections.singletonList("library-booking-events"));

            // Ждем события с таймаутом
            await().atMost(Duration.ofSeconds(10)).until(() -> {
                ConsumerRecords<String, Map> records = consumer.poll(Duration.ofMillis(100));
                return records.records("library-booking-events").iterator().hasNext();
            });

            // Читаем событие
            ConsumerRecords<String, Map> records = consumer.poll(Duration.ofMillis(1000));
            assertFalse(records.isEmpty(), "No Kafka events published");

            records.forEach(record -> {
                Map<String, Object> event = record.value();
                log.info("Received Kafka event: {}", event);

                assertEquals("BOOKED", event.get("eventType"),
                        "Event type should be BOOKED");
                assertEquals(expectedIsbn, event.get("isbn"),
                        "Event should contain ISBN: " + expectedIsbn);
            });

            log.info("Verified Kafka event for ISBN: {}", expectedIsbn);
        }
    }
}
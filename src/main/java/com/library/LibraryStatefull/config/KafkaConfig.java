package com.library.LibraryStatefull.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * Конфигурация Kafka для создания топика при запуске приложения.
 */
@Configuration
public class KafkaConfig {
    
    @Value("${booking.kafka.topic}")
    private String topicName;
    
    @Bean
    public NewTopic bookingTopic() {
        return TopicBuilder.name(topicName)
                .partitions(3)
                .replicas(1)
                .build();
    }
}
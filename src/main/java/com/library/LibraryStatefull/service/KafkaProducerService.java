package com.library.LibraryStatefull.service;

import com.library.LibraryStatefull.model.Book;
import com.library.LibraryStatefull.model.dto.BookingRequestDto;
import com.library.LibraryStatefull.model.dto.KafkaEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

/**
 * Сервис для отправки событий в Kafka.
 * Публикует события о бронировании книг.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class KafkaProducerService {
    
    private final KafkaTemplate<String, Object> kafkaTemplate;
    
    @Value("${booking.kafka.topic}")
    private String topic;
    
    /**
     * Отправить событие о бронировании книги в Kafka.
     */
    public void sendBookingEvent(Book book, BookingRequestDto requestDto, String eventType) {
        try {
            KafkaEvent event = new KafkaEvent();
            event.setEventId(java.util.UUID.randomUUID().toString());
            event.setEventType(eventType);
            event.setTimestamp(LocalDateTime.now());
            event.setIsbn(book.getIsbn());
            event.setClientId(requestDto.getClientId());
            event.setRequestId(requestDto.getRequestId());
            event.setBookTitle(book.getTitle());
            event.setBookAuthor(book.getAuthor());
            
            kafkaTemplate.send(topic, event.getEventId(), event);
            
            log.info("Sent Kafka event: {} for book {}", eventType, book.getIsbn());
            
        } catch (Exception e) {
            log.error("Failed to send Kafka event for book {}", book.getIsbn(), e);
            // Не прерываем основной поток из-за ошибки Kafka
        }
    }
}
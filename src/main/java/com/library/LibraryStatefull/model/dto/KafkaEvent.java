package com.library.LibraryStatefull.model.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * DTO для события Kafka о бронировании книги.
 */
@Data
public class KafkaEvent {
    
    private String eventId;
    private String eventType; // BOOKED, CANCELLED, etc.
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime timestamp;
    
    private String requestId;
    private String clientId;
    private String isbn;
    private String bookTitle;
    private String bookAuthor;
}
package com.library.LibraryStatefull.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDateTime;

/**
 * Сущность запроса на бронирование.
 * Обеспечивает идемпотентность через уникальный request_id.
 */
@Entity
@Table(name = "booking_requests")
@Data
public class BookingRequest {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "request_id", unique = true, nullable = false, length = 100)
    private String requestId;
    
    @Column(name = "client_id", nullable = false, length = 100)
    private String clientId;
    
    @Column(name = "isbn", nullable = false, length = 13)
    private String isbn;
    
    @Column(name = "status", nullable = false, length = 50)
    private String status;
    
    @Column(name = "request_data", columnDefinition = "jsonb")
    private String requestData;
    
    @Column(name = "response_data", columnDefinition = "jsonb")
    private String responseData;
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
package com.library.LibraryStatefull.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.library.LibraryStatefull.model.Book;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * DTO для ответа на запрос бронирования книги.
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BookingResponse {

    private boolean success;
    private String message;
    private LocalDateTime timestamp;
    private Book book;
    private String clientId;

    public BookingResponse() {
        this.timestamp = LocalDateTime.now();
    }
}
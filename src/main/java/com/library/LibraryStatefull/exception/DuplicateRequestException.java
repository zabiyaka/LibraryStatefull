package com.library.LibraryStatefull.exception;

import lombok.Getter;

/**
 * Исключение при обнаружении дублирующегося запроса.
 * Используется для обеспечения идемпотентности.
 */
@Getter
public class DuplicateRequestException extends RuntimeException {
    
    private final String requestId;
    
    public DuplicateRequestException(String requestId) {
        super("Request with id " + requestId + " has already been processed");
        this.requestId = requestId;
    }
    
    public DuplicateRequestException(String requestId, String message) {
        super(message);
        this.requestId = requestId;
    }
}
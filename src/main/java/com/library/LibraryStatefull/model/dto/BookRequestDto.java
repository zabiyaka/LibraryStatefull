package com.library.LibraryStatefull.model.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * DTO для запроса информации о книге.
 */
@Data
public class BookRequestDto {
    
    @NotBlank(message = "Request ID is required")
    private String requestId;
    
    @NotBlank(message = "Client ID is required")
    private String clientId;
}
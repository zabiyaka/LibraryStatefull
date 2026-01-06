package com.library.LibraryStatefull.model.dto;

import com.library.LibraryStatefull.model.Book;
import lombok.Data;
import java.util.List;

/**
 * DTO для ответа со списком доступных книг.
 */
@Data
public class AvailableBooksResponse {
    
    private boolean success = true;
    private String message;
    private int count;
    private List<Book> books;
    
    public AvailableBooksResponse() {
        this.message = "Success";
    }
}
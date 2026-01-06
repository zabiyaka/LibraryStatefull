package com.library.LibraryStatefull.exception;

import lombok.Getter;

/**
 * Исключение при отсутствии книги.
 */
@Getter
public class BookNotFoundException extends RuntimeException {
    
    private final String isbn;
    
    public BookNotFoundException(String isbn) {
        super("Book not found with ISBN: " + isbn);
        this.isbn = isbn;
    }
    
    public BookNotFoundException(String isbn, String message) {
        super(message);
        this.isbn = isbn;
    }
}
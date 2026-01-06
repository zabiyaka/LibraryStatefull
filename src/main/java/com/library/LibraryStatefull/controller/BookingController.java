package com.library.LibraryStatefull.controller;

import com.library.LibraryStatefull.model.Book;
import com.library.LibraryStatefull.model.dto.AvailableBooksResponse;
import com.library.LibraryStatefull.model.dto.BookingRequestDto;
import com.library.LibraryStatefull.model.dto.BookingResponse;
import com.library.LibraryStatefull.service.BookService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * REST контроллер для обработки запросов бронирования книг.
 * Реализует API согласно ТЗ Этапа 2.
 */
@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookingController {
    
    private final BookService bookService;
    
    /**
     * Получить список доступных книг.
     * GET /api/books/available
     */
    @GetMapping("/available")
    public ResponseEntity<AvailableBooksResponse> getAvailableBooks() {
        List<Book> books = bookService.getAvailableBooks();
        
        AvailableBooksResponse response = new AvailableBooksResponse();
        response.setBooks(books);
        response.setCount(books.size());
        response.setMessage("Successfully retrieved available books");
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Забронировать книгу.
     * POST /api/books/book
     * Обеспечивает идемпотентность через requestId.
     */
    @PostMapping("/book")
    public ResponseEntity<BookingResponse> bookBook(@Valid @RequestBody BookingRequestDto requestDto) {
        Book bookedBook = bookService.bookBook(requestDto);
        
        BookingResponse response = new BookingResponse();
        response.setSuccess(true);
        response.setMessage("Book successfully booked");
        response.setBook(bookedBook);
        response.setClientId(requestDto.getClientId());
        
        return ResponseEntity.ok(response);
    }
}
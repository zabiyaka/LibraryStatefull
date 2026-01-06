package com.library.LibraryStatefull.service;

import com.library.LibraryStatefull.model.Book;
import com.library.LibraryStatefull.model.BookingRequest;
import com.library.LibraryStatefull.model.dto.BookRequestDto;
import com.library.LibraryStatefull.model.dto.BookingRequestDto;
import com.library.LibraryStatefull.repository.BookRepository;
import com.library.LibraryStatefull.repository.BookingRequestRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

/**
 * Сервис для управления книгами и бронированиями.
 * Реализует бизнес-логику согласно ТЗ Этапа 2.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class BookService {

    private final BookRepository bookRepository;
    private final BookingRequestRepository bookingRequestRepository;
    private final KafkaProducerService kafkaProducerService;
    private final ObjectMapper objectMapper;

    /**
     * Получить список доступных книг.
     * GET /api/books/available
     */
    public List<Book> getAvailableBooks() {
        log.debug("Fetching available books");
        List<Book> books = bookRepository.findByAvailableTrue();
        log.info("Found {} available books", books.size());
        return books;
    }

    /**
     * Забронировать книгу с обеспечением идемпотентности.
     * POST /api/books/book
     */
    @Transactional
    public Book bookBook(BookingRequestDto requestDto) {
        String requestId = requestDto.getRequestId();

        log.debug("Processing booking request: {}", requestId);

        // Проверка идемпотентности
        bookingRequestRepository.findByRequestId(requestId)
            .ifPresent(existingRequest -> {
                log.warn("Duplicate request detected: {}", requestId);
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Request with id " + requestId + " already processed");
            });

        // Поиск книги
        Book book = bookRepository.findByIsbn(requestDto.getIsbn())
            .orElseThrow(() -> {
                log.error("Book not found with ISBN: {}", requestDto.getIsbn());
                return new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Book not found with ISBN: " + requestDto.getIsbn());
            });

        // Проверка доступности
        if (!Boolean.TRUE.equals(book.getAvailable())) {
            log.warn("Book {} is not available", requestDto.getIsbn());
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "Book is not available for booking");
        }

        // Бронирование книги
        book.setAvailable(false);
        bookRepository.save(book);

        // Сохранение запроса в БД
        saveBookingRequest(requestDto, book, "SUCCESS");

        // Отправка события в Kafka
        kafkaProducerService.sendBookingEvent(book, requestDto, "BOOKED");

        log.info("Book {} successfully booked by client {}",
            book.getIsbn(), requestDto.getClientId());

        return book;
    }

    /**
     * Сохранить запрос на бронирование в БД.
     */
    private void saveBookingRequest(BookingRequestDto requestDto, Book book, String status) {
        try {
            BookingRequest bookingRequest = new BookingRequest();
            bookingRequest.setRequestId(requestDto.getRequestId());
            bookingRequest.setClientId(requestDto.getClientId());
            bookingRequest.setIsbn(requestDto.getIsbn());
            bookingRequest.setStatus(status);

            // Сохранение данных запроса и ответа в JSON
            bookingRequest.setRequestData(objectMapper.writeValueAsString(requestDto));
            bookingRequest.setResponseData(objectMapper.writeValueAsString(book));

            bookingRequestRepository.save(bookingRequest);

        } catch (JsonProcessingException e) {
            log.error("Failed to serialize request/response data", e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                "Internal server error");
        }
    }
}
package com.library.LibraryStatefull.cucumber;

import com.library.LibraryStatefull.repository.BookRepository;
import com.library.LibraryStatefull.repository.BookingRequestRepository;
import io.cucumber.spring.CucumberContextConfiguration;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import jakarta.annotation.PostConstruct;
import java.util.List;

/**
 * Конфигурация Spring для Cucumber тестов.
 * Обеспечивает запуск приложения в тестовом режиме.
 */
@CucumberContextConfiguration
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Slf4j
@RequiredArgsConstructor
public class CucumberSpringConfiguration {

    protected final BookRepository bookRepository;
    protected final BookingRequestRepository bookingRequestRepository;

    @LocalServerPort
    protected int port;

    protected String baseUrl;

    @PostConstruct
    public void init() {
        baseUrl = "http://localhost:" + port;
        log.info("Test server started on port: {}", port);
        log.info("Base URL: {}", baseUrl);
    }

    /**
     * Сброс базы данных к исходному состоянию.
     * Вызывается перед каждым сценарием через @Before hook.
     */
    @Transactional
    public void resetDatabase() {
        log.info("Resetting database to initial state...");

        // Очистка истории бронирований
        bookingRequestRepository.deleteAll();

        // Сброс всех книг к доступному состоянию
        var allBooks = bookRepository.findAll();
        allBooks.forEach(book -> {
            // Книга "Мастер и Маргарита" должна остаться недоступной по сценарию
            if (!"9781234567899".equals(book.getIsbn())) {
                book.setAvailable(true);
            }
        });
        bookRepository.saveAll(allBooks);

        // Гарантируем, что тестовые книги существуют
        ensureTestBooksExist();

        log.info("Database reset completed. Books: {}", bookRepository.count());
    }

    /**
     * Создание тестовых книг если они не существуют.
     */
    private void ensureTestBooksExist() {
        List<String> requiredIsbns = List.of(
                "9781234567897", "9781234567898", "9781234567899",
                "9781234567900", "9781234567901"
        );

        for (String isbn : requiredIsbns) {
            if (bookRepository.findByIsbn(isbn).isEmpty()) {
                var book = new com.library.LibraryStatefull.model.Book();
                book.setIsbn(isbn);
                book.setTitle(getBookTitleByIsbn(isbn));
                book.setAuthor(getBookAuthorByIsbn(isbn));
                book.setAvailable(!isbn.equals("9781234567899")); // Третья книга недоступна
                bookRepository.save(book);
                log.debug("Created test book: {}", isbn);
            }
        }
    }

    private String getBookTitleByIsbn(String isbn) {
        return switch (isbn) {
            case "9781234567897" -> "Война и мир";
            case "9781234567898" -> "Преступление и наказание";
            case "9781234567899" -> "Мастер и Маргарита";
            case "9781234567900" -> "Евгений Онегин";
            case "9781234567901" -> "Отцы и дети";
            default -> "Test Book " + isbn;
        };
    }

    private String getBookAuthorByIsbn(String isbn) {
        return switch (isbn) {
            case "9781234567897" -> "Лев Толстой";
            case "9781234567898" -> "Федор Достоевский";
            case "9781234567899" -> "Михаил Булгаков";
            case "9781234567900" -> "Александр Пушкин";
            case "9781234567901" -> "Иван Тургенев";
            default -> "Test Author";
        };
    }
}
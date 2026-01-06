package com.library.LibraryStatefull.cucumber.steps;

import com.library.LibraryStatefull.cucumber.CucumberSpringConfiguration;
import com.library.LibraryStatefull.model.Book;
import com.library.LibraryStatefull.repository.BookRepository;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Map;

/**
 * Шаги для работы с базой данных.
 */
@Slf4j
@RequiredArgsConstructor
public class DatabaseStepDefinitions extends CucumberSpringConfiguration {

    private final BookRepository bookRepository;

    /**
     * Хук, выполняемый перед каждым сценарием.
     * Сбрасывает БД к исходному состоянию.
     */
    @Before(order = 0)
    @Transactional
    public void beforeScenario() {
        log.info("=== Starting new scenario ===");
        resetDatabase();
    }

    @Given("в базе данных есть следующие книги:")
    @Transactional
    public void givenBooksInDatabase(DataTable dataTable) {
        log.info("Setting up books in database...");

        List<Map<String, String>> books = dataTable.asMaps();
        for (Map<String, String> bookData : books) {
            String isbn = bookData.get("isbn");
            String title = bookData.get("title");
            String author = bookData.get("author");
            boolean available = Boolean.parseBoolean(bookData.get("available"));

            var book = bookRepository.findByIsbn(isbn)
                    .orElseGet(() -> {
                        var newBook = new Book();
                        newBook.setIsbn(isbn);
                        newBook.setTitle(title);
                        newBook.setAuthor(author);
                        return newBook;
                    });

            book.setAvailable(available);
            bookRepository.save(book);

            log.debug("Book setup: {} - {} (available: {})", isbn, title, available);
        }

        log.info("Database setup completed with {} books", books.size());
    }

    @Given("в базе данных нет книги с ISBN {string}")
    @Transactional
    public void givenBookNotInDatabase(String isbn) {
        log.info("Ensuring book with ISBN {} is not in database", isbn);
        bookRepository.findByIsbn(isbn).ifPresent(bookRepository::delete);
    }

    @Given("книга с ISBN {string} недоступна для бронирования")
    @Transactional
    public void givenBookIsUnavailable(String isbn) {
        log.info("Setting book {} as unavailable", isbn);
        bookRepository.findByIsbn(isbn).ifPresent(book -> {
            book.setAvailable(false);
            bookRepository.save(book);
        });
    }

    @Given("в базе данных есть доступные книги")
    @Transactional
    public void givenThereAreAvailableBooks() {
        long availableCount = bookRepository.findByAvailableTrue().size();
        log.info("There are {} available books in database", availableCount);
    }
}
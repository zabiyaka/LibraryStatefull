package com.library.LibraryStatefull.cucumber.steps;

import com.library.LibraryStatefull.cucumber.CucumberSpringConfiguration;
import io.cucumber.java.en.Then;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Шаги для валидации ответов.
 */
@Slf4j
public class ValidationStepDefinitions extends CucumberSpringConfiguration {

    private ResponseEntity<Map> lastResponse;

    @Then("в ответе должна быть структура бронирования")
    public void thenResponseShouldHaveBookingStructure() {
        assertNotNull(lastResponse, "No response received");
        Map<String, Object> body = lastResponse.getBody();
        assertNotNull(body, "Response body is null");

        // Проверяем обязательные поля
        assertTrue(body.containsKey("success"), "Response should contain 'success' field");
        assertTrue(body.containsKey("message"), "Response should contain 'message' field");
        assertTrue(body.containsKey("book"), "Response should contain 'book' field");
        assertTrue(body.containsKey("clientId"), "Response should contain 'clientId' field");

        // Проверяем структуру книги
        Map<String, Object> book = (Map<String, Object>) body.get("book");
        assertNotNull(book, "Book object should not be null");
        assertTrue(book.containsKey("isbn"), "Book should contain 'isbn' field");
        assertTrue(book.containsKey("title"), "Book should contain 'title' field");
        assertTrue(book.containsKey("author"), "Book should contain 'author' field");
        assertTrue(book.containsKey("available"), "Book should contain 'available' field");

        log.info("Verified booking response structure");
    }

    @Then("в ответе должна быть структура ошибки")
    public void thenResponseShouldHaveErrorStructure() {
        assertNotNull(lastResponse, "No response received");
        Map<String, Object> body = lastResponse.getBody();
        assertNotNull(body, "Response body is null");

        // Проверяем обязательные поля для ошибки
        assertTrue(body.containsKey("timestamp"), "Error should contain 'timestamp' field");
        assertTrue(body.containsKey("status"), "Error should contain 'status' field");
        assertTrue(body.containsKey("error"), "Error should contain 'error' field");
        assertTrue(body.containsKey("message"), "Error should contain 'message' field");

        log.info("Verified error response structure");
    }
}
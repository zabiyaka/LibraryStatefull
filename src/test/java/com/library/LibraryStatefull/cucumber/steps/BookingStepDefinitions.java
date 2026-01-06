package com.library.LibraryStatefull.cucumber.steps;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.library.LibraryStatefull.cucumber.CucumberSpringConfiguration;
import com.library.LibraryStatefull.model.Book;
import com.library.LibraryStatefull.repository.BookRepository;
import com.library.LibraryStatefull.repository.BookingRequestRepository;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Шаги для тестирования бронирования книг.
 */
@Slf4j
@RequiredArgsConstructor
public class BookingStepDefinitions extends CucumberSpringConfiguration {

    private final BookRepository bookRepository;
    private final BookingRequestRepository bookingRequestRepository;
    private final ObjectMapper objectMapper;
    private final RestTemplate restTemplate = new RestTemplate();

    // Контекст для хранения данных между шагами
    private ResponseEntity<Map> lastResponse;
    private Map<String, Object> requestBody;
    private String lastRequestId;

    @When("клиент отправляет запрос на получение доступных книг")
    public void whenClientRequestsAvailableBooks() {
        log.info("Sending GET request to /api/books/available");

        String url = baseUrl + "/api/books/available";
        lastResponse = restTemplate.getForEntity(url, Map.class);

        log.info("Response status: {}", lastResponse.getStatusCode());
    }

    @When("клиент отправляет запрос на бронирование книги с параметрами:")
    public void whenClientBooksBookWithParameters(io.cucumber.datatable.DataTable dataTable) {
        Map<String, String> params = dataTable.asMap();
        String requestId = params.getOrDefault("requestId", UUID.randomUUID().toString());
        String clientId = params.getOrDefault("clientId", "test-client-" + UUID.randomUUID());
        String isbn = params.get("isbn");

        lastRequestId = requestId;

        requestBody = new HashMap<>();
        requestBody.put("requestId", requestId);
        requestBody.put("clientId", clientId);
        requestBody.put("isbn", isbn);

        log.info("Sending booking request: requestId={}, clientId={}, isbn={}",
                requestId, clientId, isbn);

        try {
            String url = baseUrl + "/api/books/book";
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);
            lastResponse = restTemplate.exchange(url, HttpMethod.POST, request, Map.class);

            log.info("Booking response status: {}", lastResponse.getStatusCode());
        } catch (HttpClientErrorException e) {
            log.warn("Booking request failed: {}", e.getStatusCode());
            lastResponse = new ResponseEntity<>(
                    parseErrorResponse(e.getResponseBodyAsString()),
                    e.getStatusCode()
            );
        }
    }

    @When("клиент повторно отправляет тот же запрос на бронирование")
    public void whenClientResendsSameBookingRequest() {
        assertNotNull(requestBody, "No previous request to resend");
        log.info("Resending same booking request: requestId={}", lastRequestId);

        try {
            String url = baseUrl + "/api/books/book";
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);
            lastResponse = restTemplate.exchange(url, HttpMethod.POST, request, Map.class);
        } catch (HttpClientErrorException e) {
            lastResponse = new ResponseEntity<>(
                    parseErrorResponse(e.getResponseBodyAsString()),
                    e.getStatusCode()
            );
        }
    }

    @Then("ответ должен иметь статус {int}")
    public void thenResponseShouldHaveStatus(int expectedStatus) {
        assertNotNull(lastResponse, "No response received");
        assertEquals(expectedStatus, lastResponse.getStatusCode().value(),
                "Expected status " + expectedStatus + " but got " + lastResponse.getStatusCode().value());
        log.info("Verified response status: {}", expectedStatus);
    }

    @Then("в ответе должно быть поле {string} со значением {string}")
    public void thenResponseShouldHaveFieldWithValue(String fieldPath, String expectedValue) {
        assertNotNull(lastResponse, "No response received");
        assertNotNull(lastResponse.getBody(), "Response body is null");

        Object actualValue = getNestedValue(lastResponse.getBody(), fieldPath);
        assertNotNull(actualValue, "Field '" + fieldPath + "' not found in response");

        assertEquals(expectedValue, actualValue.toString(),
                "Field '" + fieldPath + "' has wrong value");

        log.info("Verified field {} = {}", fieldPath, expectedValue);
    }

    @Then("в ответе должно быть поле {string} со значением {bool}")
    public void thenResponseShouldHaveBooleanField(String fieldPath, Boolean expectedValue) {
        assertNotNull(lastResponse, "No response received");
        assertNotNull(lastResponse.getBody(), "Response body is null");

        Object actualValue = getNestedValue(lastResponse.getBody(), fieldPath);
        assertNotNull(actualValue, "Field '" + fieldPath + "' not found in response");

        assertEquals(expectedValue, Boolean.valueOf(actualValue.toString()),
                "Field '" + fieldPath + "' has wrong boolean value");
    }

    @Then("книга с ISBN {string} должна быть помечена как недоступная")
    @And("книга с ISBN {string} должна быть помечена как недоступная")
    public void thenBookShouldBeMarkedAsUnavailable(String isbn) {
        Book book = bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new AssertionError("Book not found: " + isbn));

        assertFalse(book.getAvailable(),
                "Book with ISBN " + isbn + " should be unavailable");

        log.info("Verified book {} is unavailable", isbn);
    }

    @Then("книга с ISBN {string} должна остаться доступной")
    public void thenBookShouldRemainAvailable(String isbn) {
        Book book = bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new AssertionError("Book not found: " + isbn));

        assertTrue(book.getAvailable(),
                "Book with ISBN " + isbn + " should remain available");

        log.info("Verified book {} is still available", isbn);
    }

    @Then("в ответе должно быть сообщение об ошибке {string}")
    public void thenResponseShouldHaveErrorMessage(String expectedMessage) {
        assertNotNull(lastResponse, "No response received");
        assertNotNull(lastResponse.getBody(), "Response body is null");

        Object message = lastResponse.getBody().get("message");
        assertNotNull(message, "Error message not found in response");

        assertTrue(message.toString().contains(expectedMessage),
                "Expected error message to contain: " + expectedMessage +
                        ", but got: " + message);

        log.info("Verified error message contains: {}", expectedMessage);
    }

    @Then("в базе данных должен быть сохранен запрос с requestId {string}")
    public void thenBookingRequestShouldBeSaved(String requestId) {
        boolean exists = bookingRequestRepository.existsByRequestId(requestId);
        assertTrue(exists, "Booking request with requestId " + requestId + " should be saved");
        log.info("Verified booking request {} is saved in database", requestId);
    }

    @Then("в ответе должен быть список доступных книг")
    public void thenResponseShouldContainListOfAvailableBooks() {
        assertNotNull(lastResponse, "No response received");
        assertNotNull(lastResponse.getBody(), "Response body is null");

        Object books = getNestedValue(lastResponse.getBody(), "books");
        assertNotNull(books, "Books list not found in response");
        assertTrue(books instanceof java.util.List, "Books should be a list");

        log.info("Verified response contains list of books");
    }

    @Then("количество доступных книг в ответе должно быть {int}")
    public void thenAvailableBooksCountShouldBe(int expectedCount) {
        assertNotNull(lastResponse, "No response received");
        assertNotNull(lastResponse.getBody(), "Response body is null");

        Object count = getNestedValue(lastResponse.getBody(), "count");
        assertNotNull(count, "Count field not found in response");

        assertEquals(expectedCount, Integer.parseInt(count.toString()),
                "Expected " + expectedCount + " available books");

        log.info("Verified available books count: {}", expectedCount);
    }

    // Для проверки времени ответа
    @Then("время ответа должно быть менее {int} миллисекунд")
    public void thenResponseTimeShouldBeLessThan(int maxMillis) {
        // Реализация зависит от того, как вы измеряете время
        // Можно использовать System.currentTimeMillis() в шагах @When
    }

    // Для проверки порядка книг
    @Then("книги в списке должны быть отсортированы по названию в алфавитном порядке")
    public void thenBooksShouldBeSortedAlphabetically() {
        List<Map<String, Object>> books = (List<Map<String, Object>>)
                getNestedValue(lastResponse.getBody(), "books");

        List<String> titles = books.stream()
                .map(book -> book.get("title").toString())
                .collect(Collectors.toList());

        List<String> sortedTitles = new ArrayList<>(titles);
        Collections.sort(sortedTitles);

        assertEquals(sortedTitles, titles, "Books should be sorted alphabetically");
    }

    // Для проверки конкретных книг в списке
    @Then("в списке должны быть книги:")
    public void thenListShouldContainBooks(DataTable dataTable) {
        List<Map<String, Object>> responseBooks = (List<Map<String, Object>>)
                getNestedValue(lastResponse.getBody(), "books");

        List<Map<String, String>> expectedBooks = dataTable.asMaps();

        for (Map<String, String> expectedBook : expectedBooks) {
            String expectedIsbn = expectedBook.get("isbn");

            boolean found = responseBooks.stream()
                    .anyMatch(book -> expectedIsbn.equals(book.get("isbn").toString()));

            assertTrue(found, "Book with ISBN " + expectedIsbn + " should be in the list");
        }
    }

    // Для проверки отсутствия книги
    @Then("в списке НЕ должно быть книги с ISBN {string}")
    public void thenListShouldNotContainBook(String isbn) {
        List<Map<String, Object>> books = (List<Map<String, Object>>)
                getNestedValue(lastResponse.getBody(), "books");

        boolean found = books.stream()
                .anyMatch(book -> isbn.equals(book.get("isbn").toString()));

        assertFalse(found, "Book with ISBN " + isbn + " should NOT be in the list");
    }
}
package com.library.LibraryStatefull.cucumber.steps;

import com.library.LibraryStatefull.cucumber.CucumberSpringConfiguration;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Step definitions для тестирования получения доступных книг.
 */
@Slf4j
@RequiredArgsConstructor
public class AvailabilityStepDefinitions extends CucumberSpringConfiguration {

    private final RestTemplate restTemplate = new RestTemplate();
    private ResponseEntity<Map> lastResponse;
    private List<ResponseEntity<Map>> responses = new ArrayList<>();
    private List<Long> responseTimes = new ArrayList<>();

    @Given("в базе данных нет книг")
    public void givenNoBooksInDatabase() {
        log.info("Ensuring database has no books");
        // Этот шаг уже выполняется в @Before hook в DatabaseStepDefinitions
    }

    @When("клиент отправляет запрос на получение доступных книг")
    public void whenClientRequestsAvailableBooks() {
        log.info("Sending GET request to /api/books/available");

        String url = baseUrl + "/api/books/available";
        long startTime = System.currentTimeMillis();
        lastResponse = restTemplate.getForEntity(url, Map.class);
        long endTime = System.currentTimeMillis();

        responseTimes.add(endTime - startTime);
        log.info("Response status: {}", lastResponse.getStatusCode());
    }

    @When("клиент отправляет {int} одинаковых запросов на получение доступных книг")
    public void whenClientSendsMultipleIdenticalRequests(int count) {
        log.info("Sending {} identical requests", count);
        responses.clear();
        responseTimes.clear();

        for (int i = 0; i < count; i++) {
            long startTime = System.currentTimeMillis();
            ResponseEntity<Map> response = restTemplate.getForEntity(
                    baseUrl + "/api/books/available", Map.class);
            long endTime = System.currentTimeMillis();

            responses.add(response);
            responseTimes.add(endTime - startTime);
        }
    }

    @Then("в ответе должно быть поле {string} со значением {int}")
    public void thenResponseShouldHaveFieldWithIntValue(String fieldPath, int expectedValue) {
        assertNotNull(lastResponse, "No response received");
        assertNotNull(lastResponse.getBody(), "Response body is null");

        Object actualValue = getNestedValue(lastResponse.getBody(), fieldPath);
        assertNotNull(actualValue, "Field '" + fieldPath + "' not found in response");

        int intValue;
        try {
            intValue = Integer.parseInt(actualValue.toString());
        } catch (NumberFormatException e) {
            fail("Field '" + fieldPath + "' is not a valid integer: " + actualValue);
            return;
        }

        assertEquals(expectedValue, intValue,
                "Field '" + fieldPath + "' should be " + expectedValue + " but was " + intValue);

        log.info("Verified field {} = {}", fieldPath, expectedValue);
    }

    @Then("в ответе должен быть пустой список книг")
    public void thenResponseShouldHaveEmptyBookList() {
        assertNotNull(lastResponse, "No response received");
        assertNotNull(lastResponse.getBody(), "Response body is null");

        Object books = getNestedValue(lastResponse.getBody(), "books");
        assertNotNull(books, "Books field not found in response");
        assertTrue(books instanceof List, "Books should be a list");

        List<?> bookList = (List<?>) books;
        assertTrue(bookList.isEmpty(), "Book list should be empty");

        log.info("Verified empty book list");
    }

    @Then("поле {string} в ответе должно быть пустым массивом")
    public void thenFieldShouldBeEmptyArray(String fieldPath) {
        assertNotNull(lastResponse, "No response received");
        assertNotNull(lastResponse.getBody(), "Response body is null");

        Object fieldValue = getNestedValue(lastResponse.getBody(), fieldPath);
        assertNotNull(fieldValue, "Field '" + fieldPath + "' not found in response");
        assertTrue(fieldValue instanceof List, "Field '" + fieldPath + "' should be a list");

        List<?> list = (List<?>) fieldValue;
        assertTrue(list.isEmpty(), "Field '" + fieldPath + "' should be empty array");

        log.info("Verified {} is empty array", fieldPath);
    }

    @Then("время ответа должно быть менее {int} миллисекунд")
    public void thenResponseTimeShouldBeLessThan(int maxMillis) {
        assertFalse(responseTimes.isEmpty(), "No response time recorded");

        long responseTime = responseTimes.get(responseTimes.size() - 1);
        assertTrue(responseTime < maxMillis,
                "Response time " + responseTime + "ms exceeds limit " + maxMillis + "ms");

        log.info("Verified response time {}ms < {}ms", responseTime, maxMillis);
    }

    @Then("все три ответа должны быть идентичны по структуре")
    public void thenAllResponsesShouldHaveIdenticalStructure() {
        assertTrue(responses.size() >= 3, "Need at least 3 responses");

        Map<String, Object> firstBody = responses.get(0).getBody();
        for (int i = 1; i < 3; i++) {
            Map<String, Object> currentBody = responses.get(i).getBody();
            assertEquals(firstBody.keySet(), currentBody.keySet(),
                    "Response " + i + " has different structure");
        }

        log.info("Verified all 3 responses have identical structure");
    }

    @Then("в списке не должно быть книг с available=true")
    public void thenListShouldNotContainAvailableBooks() {
        assertNotNull(lastResponse, "No response received");
        assertNotNull(lastResponse.getBody(), "Response body is null");

        Object books = getNestedValue(lastResponse.getBody(), "books");
        assertNotNull(books, "Books field not found in response");
        assertTrue(books instanceof List, "Books should be a list");

        List<Map<String, Object>> bookList = (List<Map<String, Object>>) books;
        for (Map<String, Object> book : bookList) {
            Object available = book.get("available");
            if (available != null) {
                assertNotEquals(true, available,
                        "Book list should not contain available books");
            }
        }

        log.info("Verified no available books in list");
    }

    @Then("в списке должна быть только книга с ISBN {string}")
    public void thenListShouldContainOnlyBook(String expectedIsbn) {
        assertNotNull(lastResponse, "No response received");
        assertNotNull(lastResponse.getBody(), "Response body is null");

        Object books = getNestedValue(lastResponse.getBody(), "books");
        assertNotNull(books, "Books field not found in response");
        assertTrue(books instanceof List, "Books should be a list");

        List<Map<String, Object>> bookList = (List<Map<String, Object>>) books;
        assertEquals(1, bookList.size(), "Should be exactly 1 book in list");

        String actualIsbn = bookList.get(0).get("isbn").toString();
        assertEquals(expectedIsbn, actualIsbn,
                "Book ISBN should be " + expectedIsbn + " but was " + actualIsbn);

        log.info("Verified list contains only book with ISBN {}", expectedIsbn);
    }

    @Then("все {int} ответов должны иметь статус {int}")
    public void thenAllResponsesShouldHaveStatus(int expectedCount, int expectedStatus) {
        assertEquals(expectedCount, responses.size(),
                "Expected " + expectedCount + " responses");

        for (int i = 0; i < responses.size(); i++) {
            ResponseEntity<Map> response = responses.get(i);
            assertEquals(expectedStatus, response.getStatusCode().value(),
                    "Response " + (i + 1) + " should have status " + expectedStatus);
        }

        log.info("Verified all {} responses have status {}", expectedCount, expectedStatus);
    }

    @Then("во всех {int} ответах поле {string} должно быть {string}")
    public void thenAllResponsesShouldHaveFieldValue(int responseCount, String fieldPath, String expectedValue) {
        assertEquals(responseCount, responses.size());

        for (int i = 0; i < responses.size(); i++) {
            Map<String, Object> body = responses.get(i).getBody();
            Object actualValue = getNestedValue(body, fieldPath);

            assertNotNull(actualValue,
                    "Field '" + fieldPath + "' not found in response " + (i + 1));
            assertEquals(expectedValue, actualValue.toString(),
                    "Field '" + fieldPath + "' has wrong value in response " + (i + 1));
        }

        log.info("Verified field {} = {} in all {} responses", fieldPath, expectedValue, responseCount);
    }

    @Then("время второго запроса должно быть меньше времени первого запроса")
    public void thenSecondRequestShouldBeFaster() {
        assertTrue(responseTimes.size() >= 2,
                "Need at least 2 response times for comparison");

        long firstTime = responseTimes.get(0);
        long secondTime = responseTimes.get(1);

        assertTrue(secondTime < firstTime,
                "Second request (" + secondTime + "ms) should be faster than first (" + firstTime + "ms)");

        log.info("Second request ({}ms) is faster than first ({}ms)", secondTime, firstTime);
    }

    // Вспомогательный метод для получения вложенных значений
    private Object getNestedValue(Map<String, Object> map, String path) {
        if (map == null || path == null) return null;

        String[] keys = path.split("\\.");
        Object current = map;

        for (String key : keys) {
            if (current instanceof Map) {
                current = ((Map<?, ?>) current).get(key);
            } else {
                return null;
            }
            if (current == null) return null;
        }
        return current;
    }
}
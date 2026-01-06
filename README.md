# Сервис бронирования книг (Stateful) - Этап 2

Stateful сервис "Поставщик A" для системы бронирования книг с использованием PostgreSQL, Kafka и Spring Boot.

## 📋 Техническое задание (ТЗ)

### Этап 2: Реализация stateful-сервиса «Поставщик A»
**Тема:** бронирование книги в библиотеке

**Цель:** Реализовать stateful-сервис, который:
- Возвращает информацию о доступных книгах
- Обновляет признак доступности книг
- Сохраняет в БД информацию о запросах и ответах
- Публикует событие в Kafka с информацией об операции

## 🏗️ Архитектура
1. **Клиент** → HTTP POST → **Сервис бронирования**
2. **Сервис бронирования** → SQL INSERT → **PostgreSQL**
3. **Сервис бронирования** → Kafka Producer → **Apache Kafka**
4. **Apache Kafka** → Kafka Consumer → **Другие сервисы** (если настроены)
### Схема
+----------------+         +-----------------+         +-------------------+
|                |         |                 |         |                   |
|    КЛИЕНТ      |         |   REST API      |         |   СЕРВИС          |
|                |--------▶|   (Spring Boot) |--------▶|   БРОНИРОВАНИЯ    |
| (HTTP клиент)  |  HTTP   |   Порт: 8081    |   Java  |   (Business       |
|                |         |                 |         |    Logic)         |
+----------------+         +-----------------+         +-------------------+
                                                                 │
                                                                 ├─────────────────┐
                                                                 │                 │
                                                                 ▼                 ▼
                                                      +-----------------+ +-----------------+
                                                      |                 | |                 |
                                                      |   PostgreSQL    | |    Apache       |
                                                      |   (Stateful     | |    Kafka        |
                                                      |    Database)    | |   (Events)      |
                                                      |                 | |                 |
                                                      +-----------------+ +-----------------+

## 🛠️ Технологический стек

- **Java 21** - язык программирования
- **Spring Boot 3.2.0** - фреймворк
- **PostgreSQL 15** - база данных
- **Apache Kafka** - брокер сообщений
- **Flyway** - миграции базы данных
- **Gradle 8.7** - система сборки
- **Docker & Docker Compose** - контейнеризация

## 📁 Структура проекта
```text
src/main/java/com/library/LibraryStatefull/
├── BookingApplication.java # Главный класс приложения
├── controller/ # REST контроллеры
│ └── BookingController.java
├── service/ # Бизнес-логика
│ ├── BookService.java
│ └── KafkaProducerService.java
├── repository/ # Доступ к данным
│ ├── BookRepository.java
│ └── BookingRequestRepository.java
├── model/ # Сущности и DTO
│ ├── Book.java
│ ├── BookingRequest.java
│ └── dto/
├── config/ # Конфигурации
│ ├── KafkaConfig.java
│ └── IdempotencyFilter.java
└── exception/ # Обработка ошибок
├── GlobalExceptionHandler.java
├── BookNotFoundException.java
└── DuplicateRequestException.java
```

## 🚀 Быстрый старт

### Предварительные требования

1. **Установите JDK 21**: [Oracle JDK](https://www.oracle.com/java/technologies/javase/jdk21-archive-downloads.html) или [OpenJDK](https://jdk.java.net/21/)
2. **Установите Docker и Docker Compose**: [Docker Desktop](https://www.docker.com/products/docker-desktop/)
3. **Установите Gradle 8.7** (опционально, можно использовать wrapper)

### Запуск инфраструктуры

```bash
# Запуск PostgreSQL и Kafka
docker-compose up -d

# Проверка работы контейнеров
docker-compose ps

# Остановка инфраструктуры
docker-compose down
```
### Сборка и запуск приложения
```bash
# Сборка проекта
./gradlew clean build

# Запуск приложения
./gradlew bootRun

# Или запуск через jar файл
java -jar build/libs/library-statefull-service.jar
```
Приложение будет доступно по адресу: http://localhost:8081

## ⚡Kafka события

**Сервис** публикует события в Kafka при успешном бронировании книги. 

**Что происходит при бронировании:**
1. Клиент отправляет HTTP POST запрос
2. Сервис проверяет доступность книги
3. Сервис сохраняет бронирование в PostgreSQL
4. Сервис публикует событие в Kafka
5. Клиент получает HTTP ответ
6. Другие сервисы (если есть) могут подписываться на этот топик

**Топик:** `library-booking-events`

**Кто публикует:** Сервис бронирования книг (поставщик A)

**Кто может подписываться:**
- Сервис нотификаций (отправка email/SMS)
- Сервис аналитики (сбор статистики)
- Сервис логирования (централизованное логирование)
- Другие потребители событий

**Для чего нужны события Kafka:**
1. Аналитика - сбор статистики бронирований
2. Нотификации - отправка уведомлений клиентам
3. Логирование - централизованное логирование операций
4. Интеграция - взаимодействие с другими системами

**Структура события:**
```json
{
  "eventId": "550e8400-e29b-41d4-a716-446655440000",
  "eventType": "BOOKED",
  "timestamp": "2026-01-06 17:30:00",
  "requestId": "req-001",
  "clientId": "client-001",
  "isbn": "9781234567897",
  "bookTitle": "Война и мир",
  "bookAuthor": "Лев Толстой"
}
```
Код, который публикует событие (KafkaProducerService.java):
```java
@Service
public class KafkaProducerService {
    public void sendBookingEvent(Book book, BookingRequestDto requestDto, String eventType) {
        KafkaEvent event = new KafkaEvent();
        event.setEventType("BOOKED");
        // ... заполнение данных
        kafkaTemplate.send(topic, event.getEventId(), event);
    }
}
```

## 🛠️ Технологический стек

- **Java 21** - язык программирования
- **Spring Boot 3.2.0** - фреймворк
- **PostgreSQL 15** - база данных (stateful хранилище)
- **Apache Kafka** - брокер сообщений (асинхронные события)
- **Flyway** - миграции базы данных
- **Gradle 8.7** - система сборки
- **Docker & Docker Compose** - контейнеризация

## 📡 API Endpoints

### 1. Получить список доступных книг
```http
GET /api/books/available
```
Ответ:
```json
	
success	true
message	"Successfully retrieved available books"
count	3
books	

id	3
isbn	"9781234567899"
title	"Мастер и Маргарита"
author	"Михаил Булгаков"
available	true
createdAt	"2026-01-03T22:49:35.851215"
updatedAt	"2026-01-03T22:49:35.851215"

id	5
isbn	"9781234567901"
title	"Отцы и дети"
author	"Иван Тургенев"
available	true
createdAt	"2026-01-03T22:49:35.851215"
updatedAt	"2026-01-03T22:49:35.851215"

id	2
isbn	"9781234567898"
title	"Преступление и наказание"
author	"Федор Достоевский"
available	true
createdAt	"2026-01-03T22:49:35.851215"
updatedAt	"2026-01-03T22:49:35.851215"
```
### 2. Забронировать книгу
```http
POST /api/books/book
Content-Type: application/json
```
**Тело запроса:**
```json
{
  "requestId": "unique-request-id-123",
  "clientId": "client-001",
  "isbn": "9781234567897"
}
```
## Ошибки:

**400 Bad Request** - некорректный запрос
**404 Not Found** - книга не найдена
**409 Conflict** - дублирующий запрос (идемпотентность)
**500 Internal Server Error** - внутренняя ошибка сервера

### 4. 🧪 Примеры использования
**Получение доступных книг**
```bash
curl http://localhost:8081/api/books/available
```
**Бронирование книги (происходит по ISBN книги)**
```bash
curl -X POST http://localhost:8081/api/books/book \
  -H "Content-Type: application/json" \
  -d '{
    "requestId": "req-001",
    "clientId": "client-001",
    "isbn": "9781234567897"
  }'
```
**🔒Проверка идемпотентности**
Сервис обеспечивает идемпотентность через уникальный **requestId**:

- Каждый запрос должен содержать уникальный requestId
- При повторном запросе с тем же requestId возвращается ответ из кэша (ошибка 409)
- Информация о всех запросах сохраняется в БД

```bash
# Первый запрос - успех
curl -X POST http://localhost:8081/api/books/book \
  -H "Content-Type: application/json" \
  -d '{"requestId": "test-123", "clientId": "client-001", "isbn": "9781234567898"}'

# Второй запрос с тем же requestId - ошибка 409 Conflict
curl -X POST http://localhost:8081/api/books/book \
  -H "Content-Type: application/json" \
  -d '{"requestId": "test-123", "clientId": "client-001", "isbn": "9781234567898"}'
```

## 📈 Мониторинг и логирование
### Actuator Endpoints
**/actuator/health** - состояние приложения

**/actuator/info** - информация о приложении

**/actuator/metrics** - метрики приложения

## Логирование
Логи пишутся в:

- Консоль (форматированный вывод)
- Файл **logs/booking-service.log**
- Уровни логирования настраиваются в **application.yml**

**Просмотр логов**
```bash
# Логи приложения
tail -f logs/booking-service.log
# Логи Docker контейнеров
docker-compose logs -f
# Логи Kafka
docker-compose logs -f kafka
```
## 📊 База данных
#### Таблицы
1. books - информация о книгах
**id (BIGSERIAL)** - уникальный идентификатор
**isbn (VARCHAR)** - ISBN книги
**title (VARCHAR)** - название
**author (VARCHAR)** - автор
**available (BOOLEAN)** - доступность
2. booking_requests - история бронирований
**id (BIGSERIAL)** - уникальный идентификатор
**request_id (VARCHAR)** - идемпотентный ключ
**client_id (VARCHAR)** - идентификатор клиента
**isbn (VARCHAR)** - ISBN книги
**status (VARCHAR)** - статус обработки
**request_data (TEXT)** - данные запроса
**response_data (TEXT)** - данные ответа

#### Миграции
Миграции управляются через Flyway:
- V1__create_initial_tables.sql - создание таблиц
- V2__insert_sample_data.sql - тестовые данные
# 🧪 Тесты
```text
LibraryStatefull/
├── src/
│   ├── main/                              # Основной код приложения
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── library/
│   │   │           └── LibraryStatefull/
│   │   │               ├── BookingApplication.java
│   │   │               ├── controller/
│   │   │               │   └── BookingController.java
│   │   │               ├── service/
│   │   │               │   ├── BookService.java
│   │   │               │   └── KafkaProducerService.java
│   │   │               ├── repository/
│   │   │               │   ├── BookRepository.java
│   │   │               │   └── BookingRequestRepository.java
│   │   │               ├── model/
│   │   │               │   ├── Book.java
│   │   │               │   ├── BookingRequest.java
│   │   │               │   └── dto/
│   │   │               ├── config/
│   │   │               │   ├── KafkaConfig.java
│   │   │               │   └── IdempotencyFilter.java
│   │   │               └── exception/
│   │   │                   ├── GlobalExceptionHandler.java
│   │   │                   ├── BookNotFoundException.java
│   │   │                   └── DuplicateRequestException.java
│   │   └── resources/
│   │       ├── application.yml
│   │       ├── db/
│   │       │   └── migration/
│   │       └── ...
│   │
│   └── test/                              # ТЕСТОВЫЙ КОД
│       ├── java/
│       │   └── com/
│       │       └── library/
│       │           └── LibraryStatefull/
│       │               ├── unit/                          # Unit тесты
│       │               │   ├── service/
│       │               │   │   └── BookServiceTest.java
│       │               │   └── controller/
│       │               │       └── BookingControllerTest.java
│       │               │
│       │               └── cucumber/                      # CUCUMBER E2E ТЕСТЫ
│       │                   ├── CucumberSpringConfiguration.java
│       │                   ├── runner/
│       │                   │   └── CucumberTestRunner.java
│       │                   │
│       │                   └── steps/                     # STEP DEFINITIONS
│       │                       ├── BookingStepDefinitions.java
│       │                       ├── DatabaseStepDefinitions.java
│       │                       ├── KafkaStepDefinitions.java
│       │                       ├── ValidationStepDefinitions.java
│       │                       └── CleanupStepDefinitions.java
│       │
│       └── resources/
│           ├── application-test.yml       # Конфигурация для тестов
│           │
│           └── cucumber/                  # CUCUMBER РЕСУРСЫ
│               ├── cucumber.properties    # Конфигурация Cucumber
│               │
│               └── features/              # ФАЙЛЫ СЦЕНАРИЕВ (.feature)
│                   ├── booking/           # Тесты бронирования
│                   │   ├── 01_successful_booking.feature
│                   │   ├── 02_duplicate_booking.feature
│                   │   ├── 03_unavailable_book.feature
│                   │   ├── 04_book_not_found.feature
│                   │   ├── 05_validation_errors.feature
│                   │   └── 06_integration.feature
│                   │
│                   ├── availability/      # Тесты доступности
│                   │   ├── 01_get_available_books.feature
│                   │   └── 02_empty_availability.feature
│                   │
│                   └── kafka/             # Тесты Kafka (опционально)
│                       └── 01_kafka_events.feature
│
├── build.gradle                          # Конфигурация сборки
├── docker-compose.yml                    # Docker инфраструктура
├── README.md
└── ...
```
### 📞 Поддержка
**Контакты**
Разработчик: Крючков Николай Николаевич
Куратор: Савкин Алексей Александрович
Куратор: Фоломушкин Сергей Евгеньевич
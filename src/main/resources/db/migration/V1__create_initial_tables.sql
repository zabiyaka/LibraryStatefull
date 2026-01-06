-- Таблица книг
CREATE TABLE books (
    id BIGSERIAL PRIMARY KEY,  -- Используем BIGSERIAL вместо SERIAL
    isbn VARCHAR(13) UNIQUE NOT NULL,
    title VARCHAR(255) NOT NULL,
    author VARCHAR(255) NOT NULL,
    available BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Таблица запросов на бронирование (для идемпотентности)
CREATE TABLE booking_requests (
    id BIGSERIAL PRIMARY KEY,  -- Используем BIGSERIAL вместо SERIAL
    request_id VARCHAR(100) UNIQUE NOT NULL,
    client_id VARCHAR(100) NOT NULL,
    isbn VARCHAR(13) NOT NULL,
    status VARCHAR(50) NOT NULL,
    request_data TEXT NOT NULL,
    response_data TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Индексы для оптимизации
CREATE INDEX idx_books_isbn ON books(isbn);
CREATE INDEX idx_books_available ON books(available) WHERE available = TRUE;
CREATE INDEX idx_booking_requests_request_id ON booking_requests(request_id);
CREATE INDEX idx_booking_requests_created_at ON booking_requests(created_at);
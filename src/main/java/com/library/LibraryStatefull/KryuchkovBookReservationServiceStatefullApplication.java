package com.library.LibraryStatefull;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Главный класс приложения для сервиса бронирования книг.
 * Реализует stateful-сервис "Поставщик A" согласно ТЗ.
 */
@SpringBootApplication
public class KryuchkovBookReservationServiceStatefullApplication {
    public static void main(String[] args) {
        SpringApplication.run(KryuchkovBookReservationServiceStatefullApplication.class, args);
    }
}
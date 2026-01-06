package com.library.LibraryStatefull.repository;

import com.library.LibraryStatefull.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

/**
 * Репозиторий для работы с книгами.
 * Расширяет JpaRepository для CRUD операций.
 */
@Repository
public interface BookRepository extends JpaRepository<Book, Long> {
    
    /**
     * Найти книгу по ISBN.
     */
    Optional<Book> findByIsbn(String isbn);
    
    /**
     * Найти все доступные книги.
     * Используется WHERE available = true для оптимизации.
     */
    @Query("SELECT b FROM Book b WHERE b.available = true ORDER BY b.title")
    List<Book> findByAvailableTrue();
    
    /**
     * Проверить, доступна ли книга по ISBN.
     */
    @Query("SELECT CASE WHEN COUNT(b) > 0 THEN true ELSE false END FROM Book b WHERE b.isbn = ?1 AND b.available = true")
    boolean existsByIsbnAndAvailableTrue(String isbn);
}
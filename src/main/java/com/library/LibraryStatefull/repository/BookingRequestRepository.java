package com.library.LibraryStatefull.repository;

import com.library.LibraryStatefull.model.BookingRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;

/**
 * Репозиторий для работы с запросами на бронирование.
 * Обеспечивает проверку идемпотентности.
 */
@Repository
public interface BookingRequestRepository extends JpaRepository<BookingRequest, Long> {
    
    /**
     * Найти запрос по уникальному идентификатору.
     * Используется для проверки дубликатов.
     */
    Optional<BookingRequest> findByRequestId(String requestId);
    
    /**
     * Проверить, существует ли запрос с данным requestId.
     */
    boolean existsByRequestId(String requestId);
    
    /**
     * Найти все запросы по clientId.
     */
    @Query("SELECT br FROM BookingRequest br WHERE br.clientId = ?1 ORDER BY br.createdAt DESC")
    List<BookingRequest> findByClientId(String clientId);
}
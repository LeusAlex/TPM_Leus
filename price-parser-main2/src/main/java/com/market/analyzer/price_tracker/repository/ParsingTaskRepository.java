package com.market.analyzer.price_tracker.repository;

import com.market.analyzer.price_tracker.domain.PriceScanJob;
import com.market.analyzer.price_tracker.domain.ParsingTaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Репозиторий для задач парсинга.
 */
@Repository
public interface ParsingTaskRepository extends JpaRepository<PriceScanJob, Long> {

    /**
     * Найти самую старую задачу в указанном статусе.
     */
    default Optional<PriceScanJob> findFirstByStatusOrderByCreatedAtAsc(ParsingTaskStatus status) {
        return findFirstByStatusOrderByCreatedAtAsc(status.name());
    }

    /**
     * Найти все задачи с указанным статусом.
     */
    default List<PriceScanJob> findByStatus(ParsingTaskStatus status) {
        return findByStatus(status.name());
    }

    // Реальные методы для работы со строковым статусом
    Optional<PriceScanJob> findFirstByStatusOrderByCreatedAtAsc(String status);
    List<PriceScanJob> findByStatus(String status);
}
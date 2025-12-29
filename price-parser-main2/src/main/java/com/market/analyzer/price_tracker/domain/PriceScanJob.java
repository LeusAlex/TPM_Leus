package com.market.analyzer.price_tracker.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "scan_jobs")
@Getter
@Setter
public class PriceScanJob {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * URL для сканирования цен.
     */
    @Column(name = "target_url", nullable = false, length = 1000)
    private String targetUrl;

    /**
     * Текущий статус задачи сканирования.
     */
    @Column(nullable = false, length = 32)
    private String status; // Оставляем как String

    /**
     * Сообщение об ошибке (если возникла).
     */
    @Column(name = "error_message", length = 2000)
    private String errorMessage;

    /**
     * Время создания задачи.
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Время последнего обновления задачи.
     */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;


    public String getUrl() {
        return this.targetUrl;
    }

    public void setUrl(String url) {
        this.targetUrl = url;
    }


    public void setStatus(String status) {
        this.status = status;
    }

    @PrePersist
    public void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
        if (this.status == null) {
            this.status = ParsingTaskStatus.NEW.toString();
        }
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
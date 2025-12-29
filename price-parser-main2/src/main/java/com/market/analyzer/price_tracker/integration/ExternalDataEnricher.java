package com.market.analyzer.price_tracker.integration;

import com.market.analyzer.price_tracker.integration.dto.ExternalProductInfoResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;

/**
 * Клиент для получения дополнительной информации о товаре из внешнего сервиса.
 */
@Slf4j
@Service
public class ExternalDataEnricher {

    private final WebClient webClient;
    private final boolean enabled;
    private final long timeoutMs;

    public ExternalDataEnricher(
            @Qualifier("externalProductInfoWebClient") WebClient webClient,
            @Value("${price-parser.external-service.enabled:false}") boolean enabled,
            @Value("${price-parser.external-service.timeout-ms:1000}") long timeoutMs
    ) {
        this.webClient = webClient;
        this.enabled = enabled;
        this.timeoutMs = timeoutMs;
    }

    /**
     * Получить дополнительную информацию о товаре по URL.
     */
    public ExternalProductInfoResponse fetchAdditionalInfo(String productUrl) {
        if (!enabled) {
            log.debug("Внешний сервис доп. информации отключен, пропускаем вызов");
            return null;
        }

        try {
            log.debug("Запрос доп. информации для товара: {}", productUrl);
            return webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/product-info")
                            .queryParam("url", productUrl)
                            .build())
                    .retrieve()
                    .bodyToMono(ExternalProductInfoResponse.class)
                    .timeout(Duration.ofMillis(timeoutMs))
                    .block();
        } catch (Exception e) {
            log.warn("Ошибка при получении внешней информации для {}: {}", productUrl, e.getMessage());
            return null;
        }
    }
}
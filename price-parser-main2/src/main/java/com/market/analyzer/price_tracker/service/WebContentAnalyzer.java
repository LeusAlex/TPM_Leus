package com.market.analyzer.price_tracker.service;

import com.market.analyzer.price_tracker.integration.ExternalDataEnricher;
import com.market.analyzer.price_tracker.integration.dto.ExternalProductInfoResponse;
import com.market.analyzer.price_tracker.domain.MarketItem;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URI;
import java.net.URISyntaxException;
import java.time.LocalDateTime;
import java.util.Random;

@Slf4j
@Service
@RequiredArgsConstructor
public class WebContentAnalyzer {

    private static final int MIN_PRICE = 10;
    private static final int MAX_PRICE = 99;
    private static final int PRICE_SCALE = 2;

    private final ExternalDataEnricher externalProductInfoClient;
    private final Random random = new Random();

    /**
     * "Парсит" товар по URL и возвращает заполненный объект MarketItem.
     */
    public MarketItem parseProduct(String url) {
        log.info("Начало парсинга товара по URL: {}", url);

        MarketItem product = new MarketItem();
        product.setSourceUrl(url);
        product.setName(extractNameFromUrl(url));
        product.setDescription("Demo product parsed from " + url);

        BigDecimal price = generateRandomPrice();
        product.setPrice(price);
        product.setPublicationDate(LocalDateTime.now());

        log.debug("Создан базовый продукт: name='{}', price={}", product.getName(), price);

        enrichProductWithExternalInfo(product, url);

        log.info("Успешно распарсен товар '{}' по URL: {}", product.getName(), url);
        return product;
    }

    /**
     * Генерирует случайную цену в заданном диапазоне.
     */
    private BigDecimal generateRandomPrice() {
        int priceValue = MIN_PRICE + random.nextInt(MAX_PRICE - MIN_PRICE + 1);
        return BigDecimal.valueOf(priceValue)
                .setScale(PRICE_SCALE, RoundingMode.HALF_UP);
    }

    /**
     * Обогащает продукт дополнительной информацией из внешнего сервиса.
     */
    private void enrichProductWithExternalInfo(MarketItem product, String url) {
        try {
            ExternalProductInfoResponse externalInfo = externalProductInfoClient.fetchAdditionalInfo(url);
            if (externalInfo != null) {
                String extraInfo = String.format(" [external category=%s, rating=%s, currency=%s]",
                        externalInfo.getCategory(),
                        externalInfo.getRating(),
                        externalInfo.getCurrency());
                product.setDescription(product.getDescription() + extraInfo);
                log.debug("Продукт обогащен внешней информацией: {}", extraInfo);
            } else {
                log.debug("Внешний сервис не вернул информацию для URL: {}", url);
            }
        } catch (Exception e) {
            log.warn("Ошибка при получении информации из внешнего сервиса для URL: {}", url, e);
        }
    }

    /**
     * Извлечение "имени товара" из URL.
     */
    private String extractNameFromUrl(String url) {
        try {
            URI uri = new URI(url);
            String path = uri.getPath();

            if (path == null || path.isBlank()) {
                String productName = "Product from " + uri.getHost();
                log.debug("Путь URL пустой, сгенерировано имя: {}", productName);
                return productName;
            }

            String[] segments = path.split("/");
            String lastSegment = segments[segments.length - 1];

            if (lastSegment.isBlank()) {
                String productName = "Product from " + uri.getHost();
                log.debug("Последний сегмент пути пустой, сгенерировано имя: {}", productName);
                return productName;
            }

            String normalizedName = lastSegment
                    .replace('-', ' ')
                    .replace('_', ' ')
                    .trim();

            if (normalizedName.isEmpty()) {
                String productName = "Product from " + uri.getHost();
                log.debug("Нормализованное имя пустое, сгенерировано имя: {}", productName);
                return productName;
            }

            String capitalizedName = normalizedName.substring(0, 1).toUpperCase() +
                    normalizedName.substring(1);

            log.debug("Извлечено имя '{}' из URL: {}", capitalizedName, url);
            return capitalizedName;

        } catch (URISyntaxException e) {
            log.warn("Некорректный URL синтаксис: {}, используется имя по умолчанию", url, e);
            return "Product from URL";
        }
    }
}
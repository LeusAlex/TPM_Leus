package com.market.analyzer.price_tracker.service;

import com.market.analyzer.price_tracker.domain.MarketItem;
import com.market.analyzer.price_tracker.repository.ProductRepository;
import com.market.analyzer.price_tracker.web.dto.ProductResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Сервис получения товаров с параллельной фильтрацией/сортировкой.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProductAnalysisService {

    private final ProductRepository productRepository;

    /**
     * Возвращает отфильтрованный и отсортированный список товаров.
     */
    public List<ProductResponse> getFilteredProducts(ItemFilterCriteria criteria) {
        log.debug("Получение отфильтрованных товаров с критериями: {}", criteria);

        List<MarketItem> allProducts = productRepository.findAll();
        log.debug("Найдено {} товаров в базе данных", allProducts.size());

        Stream<MarketItem> stream = allProducts.parallelStream();

        if (criteria.getQuery() != null && !criteria.getQuery().isBlank()) {
            String query = criteria.getQuery().toLowerCase(Locale.ROOT);
            stream = stream.filter(product ->
                    product.getName() != null && product.getName().toLowerCase(Locale.ROOT).contains(query)
            );
            log.debug("Применен фильтр по запросу: '{}'", criteria.getQuery());
        }

        BigDecimal minPrice = criteria.getMinPrice();
        BigDecimal maxPrice = criteria.getMaxPrice();

        if (minPrice != null) {
            stream = stream.filter(product ->
                    product.getPrice() != null && product.getPrice().compareTo(minPrice) >= 0
            );
            log.debug("Применен фильтр минимальной цены: {}", minPrice);
        }
        if (maxPrice != null) {
            stream = stream.filter(product ->
                    product.getPrice() != null && product.getPrice().compareTo(maxPrice) <= 0
            );
            log.debug("Применен фильтр максимальной цены: {}", maxPrice);
        }

        ItemSortField sortBy = criteria.getSortBy() != null
                ? criteria.getSortBy()
                : ItemSortField.PRICE;

        SortOrder direction = criteria.getDirection() != null
                ? criteria.getDirection()
                : SortOrder.DESC;

        log.debug("Сортировка по полю: {}, направление: {}", sortBy, direction);

        Comparator<MarketItem> comparator = buildComparator(sortBy, direction);
        stream = stream.sorted(comparator);

        int page = criteria.getPage();
        int size = criteria.getSize();

        List<ProductResponse> result = stream
                .skip((long) page * size)
                .limit(size)
                .map(this::toProductResponse)
                .collect(Collectors.toList());

        log.debug("Возвращено {} товаров (страница {}, размер {})",
                result.size(), page, size);

        return result;
    }

    private Comparator<MarketItem> buildComparator(ItemSortField sortBy, SortOrder direction) {
        Comparator<MarketItem> comparator;

        switch (sortBy) {
            case NAME:
                comparator = Comparator.comparing(
                        product -> product.getName() == null ? "" : product.getName(),
                        String.CASE_INSENSITIVE_ORDER
                );
                break;
            case PUBLICATION_DATE:
                comparator = Comparator.comparing(
                        MarketItem::getPublicationDate,
                        Comparator.nullsLast(Comparator.naturalOrder())
                );
                break;
            case PRICE:
            default:
                comparator = Comparator.comparing(
                        MarketItem::getPrice,
                        Comparator.nullsLast(Comparator.naturalOrder())
                );
                break;
        }

        if (direction == SortOrder.DESC) {
            comparator = comparator.reversed();
        }

        return comparator;
    }

    private ProductResponse toProductResponse(MarketItem product) {
        ProductResponse dto = new ProductResponse();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setPrice(product.getPrice());
        dto.setPublicationDate(product.getPublicationDate());
        dto.setSourceUrl(product.getSourceUrl());
        return dto;
    }
}
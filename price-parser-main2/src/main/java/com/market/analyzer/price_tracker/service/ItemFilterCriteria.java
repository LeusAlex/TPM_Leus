package com.market.analyzer.price_tracker.service;

import java.math.BigDecimal;

/**
 * Критерии фильтрации/сортировки товаров.
 */
public class ItemFilterCriteria {

    private String query;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private ItemSortField sortBy;
    private SortOrder direction;
    private int page;
    private int size;

    public ItemFilterCriteria() {
    }

    public String getQuery() {
        return query;
    }

    public void setQuery(String query) {
        this.query = query;
    }

    public BigDecimal getMinPrice() {
        return minPrice;
    }

    public void setMinPrice(BigDecimal minPrice) {
        this.minPrice = minPrice;
    }

    public BigDecimal getMaxPrice() {
        return maxPrice;
    }

    public void setMaxPrice(BigDecimal maxPrice) {
        this.maxPrice = maxPrice;
    }

    public ItemSortField getSortBy() {
        return sortBy;
    }

    public void setSortBy(ItemSortField sortBy) {
        this.sortBy = sortBy;
    }

    public SortOrder getDirection() {
        return direction;
    }

    public void setDirection(SortOrder direction) {
        this.direction = direction;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = Math.max(page, 0);
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size <= 0 ? 20 : size;
    }
}

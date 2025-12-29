package com.market.analyzer.price_tracker.repository;

import com.market.analyzer.price_tracker.domain.MarketItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepository extends JpaRepository<MarketItem, Long> {
}

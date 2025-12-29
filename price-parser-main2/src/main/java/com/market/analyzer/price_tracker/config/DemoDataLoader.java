package com.market.analyzer.price_tracker.config;

import com.market.analyzer.price_tracker.repository.ParsingTaskRepository;
import com.market.analyzer.price_tracker.domain.PriceScanJob;
import com.market.analyzer.price_tracker.domain.ParsingTaskStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DemoDataLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataLoader.class);
    private final ParsingTaskRepository parsingTaskRepository;

    public DemoDataLoader(ParsingTaskRepository parsingTaskRepository) {
        this.parsingTaskRepository = parsingTaskRepository;
    }

    @Override
    public void run(String... args) {
        // Очищаем старые данные при каждом запуске (для демо)
        parsingTaskRepository.deleteAll();
        log.info("Cleared existing parsing tasks");

        List<String> demoUrls = List.of(
                "https://example.com/product/100",
                "https://example.com/product/200",
                "https://example.com/product/300",
                "https://example.org/item/450",
                "https://shop.example.net/goods/1000",
                "https://example.com/product/400",
                "https://example.org/item/550"
        );

        for (String url : demoUrls) {
            PriceScanJob task = new PriceScanJob();
            task.setUrl(url);
            task.setStatus(ParsingTaskStatus.NEW.toString()); // Добавить .toString()
            parsingTaskRepository.save(task);
        }

        log.info("Initialized {} parsing tasks with demo URLs", demoUrls.size());
    }
}
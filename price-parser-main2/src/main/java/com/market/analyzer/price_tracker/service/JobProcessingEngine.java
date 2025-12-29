package com.market.analyzer.price_tracker.service;

import com.market.analyzer.price_tracker.domain.PriceScanJob;
import com.market.analyzer.price_tracker.domain.ParsingTaskStatus;
import com.market.analyzer.price_tracker.domain.MarketItem;
import com.market.analyzer.price_tracker.repository.ParsingTaskRepository;
import com.market.analyzer.price_tracker.repository.ProductRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.ExecutorService;

@Slf4j
@Service
public class JobProcessingEngine {

    private final ParsingTaskRepository parsingTaskRepository;
    private final ProductRepository productRepository;
    private final WebContentAnalyzer priceParsingService;
    private final ExecutorService parsingExecutorService;
    private final int maxTasksPerTick;

    public JobProcessingEngine(
            ParsingTaskRepository parsingTaskRepository,
            ProductRepository productRepository,
            WebContentAnalyzer priceParsingService,
            @Qualifier("parsingExecutorService") ExecutorService parsingExecutorService,
            @Value("${price-parser.parser.max-tasks-per-tick:10}") int maxTasksPerTick
    ) {
        this.parsingTaskRepository = parsingTaskRepository;
        this.productRepository = productRepository;
        this.priceParsingService = priceParsingService;
        this.parsingExecutorService = parsingExecutorService;
        this.maxTasksPerTick = maxTasksPerTick;
    }

    public void submitNewTasksForParsing() {
        List<PriceScanJob> newTasks = parsingTaskRepository.findByStatus(ParsingTaskStatus.NEW);

        if (newTasks.isEmpty()) {
            log.debug("Не найдено новых задач для парсинга");
            return;
        }

        List<PriceScanJob> tasksToProcess = newTasks.stream()
                .limit(maxTasksPerTick)
                .toList();

        log.info("Отправка {} задач парсинга на обработку", tasksToProcess.size());

        for (PriceScanJob task : tasksToProcess) {
            Long taskId = task.getId();

            task.setStatus(ParsingTaskStatus.IN_PROGRESS.toString());
            task.setErrorMessage(null);
            parsingTaskRepository.save(task);

            parsingExecutorService.submit(() -> {
                try {
                    processTask(taskId);
                } catch (Exception ex) {
                    log.error("Неожиданная ошибка при обработке задачи {}", taskId, ex);
                }
            });
        }
    }

    public void processTask(Long taskId) {
        PriceScanJob task = parsingTaskRepository.findById(taskId)
                .orElseThrow(() -> new IllegalStateException("ParsingTask не найден: " + taskId));

        try {
            log.debug("Начата обработка задачи {} с URL {}", taskId, task.getUrl());

            MarketItem product = priceParsingService.parseProduct(task.getUrl());
            productRepository.save(product);

            task.setStatus(ParsingTaskStatus.COMPLETED.toString());
            task.setErrorMessage(null);

            log.info("Задача {} успешно завершена", taskId);
        } catch (Exception e) {
            task.setStatus(ParsingTaskStatus.FAILED.toString());
            task.setErrorMessage(e.getMessage());
            log.warn("Не удалось обработать задачу {} для url {}: {}",
                    taskId, task.getUrl(), e.getMessage());
        }

        parsingTaskRepository.save(task);
    }
}
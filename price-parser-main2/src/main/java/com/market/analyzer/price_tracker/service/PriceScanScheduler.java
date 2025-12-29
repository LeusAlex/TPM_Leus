package com.market.analyzer.price_tracker.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class PriceScanScheduler {

    private static final Logger log = LoggerFactory.getLogger(PriceScanScheduler.class);

    private final JobProcessingEngine processingService;

    public PriceScanScheduler(JobProcessingEngine processingService) {
        this.processingService = processingService;
    }

    @Scheduled(fixedDelayString = "${price-parser.scheduler.delay-ms:10000}")
    public void scheduleParsingCycle() {
        log.debug("ParsingScheduler tick: checking for new tasks");
        processingService.submitNewTasksForParsing();
    }
}

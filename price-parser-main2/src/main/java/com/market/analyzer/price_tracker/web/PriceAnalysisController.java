package com.market.analyzer.price_tracker.web;

import com.market.analyzer.price_tracker.domain.PriceScanJob;
import com.market.analyzer.price_tracker.domain.ParsingTaskStatus;
import com.market.analyzer.price_tracker.domain.MarketItem;
import com.market.analyzer.price_tracker.repository.ParsingTaskRepository;
import com.market.analyzer.price_tracker.repository.ProductRepository;
import com.market.analyzer.price_tracker.service.ItemFilterCriteria;
import com.market.analyzer.price_tracker.service.ProductAnalysisService;
import com.market.analyzer.price_tracker.service.ItemSortField;
import com.market.analyzer.price_tracker.service.SortOrder;
import com.market.analyzer.price_tracker.web.dto.CreateParsingTaskRequest;
import com.market.analyzer.price_tracker.web.dto.ProductResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping
public class PriceAnalysisController {

    private final ParsingTaskRepository parsingTaskRepository;
    private final ProductRepository productRepository;
    private final ProductAnalysisService productQueryService;

    public PriceAnalysisController(ParsingTaskRepository parsingTaskRepository,
                                   ProductRepository productRepository,
                                   ProductAnalysisService productQueryService) {
        this.parsingTaskRepository = parsingTaskRepository;
        this.productRepository = productRepository;
        this.productQueryService = productQueryService;
    }

    /**
     * ОСНОВНОЙ ЭНДПОИНТ - соответствует требованию /answer
     */
    @GetMapping("/answer")
    public ResponseEntity<List<ProductResponse>> getAnswer(
            @RequestParam(name = "q", required = false) String query,
            @RequestParam(name = "minPrice", required = false) BigDecimal minPrice,
            @RequestParam(name = "maxPrice", required = false) BigDecimal maxPrice,
            @RequestParam(name = "sortBy", defaultValue = "PRICE") ItemSortField sortBy,
            @RequestParam(name = "direction", defaultValue = "DESC") SortOrder direction,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "20") int size
    ) {
        log.info("Запрос к эндпоинту /answer с параметрами: query={}, minPrice={}, maxPrice={}, sortBy={}, direction={}, page={}, size={}",
                query, minPrice, maxPrice, sortBy, direction, page, size);

        ItemFilterCriteria criteria = new ItemFilterCriteria();
        criteria.setQuery(query);
        criteria.setMinPrice(minPrice);
        criteria.setMaxPrice(maxPrice);
        criteria.setSortBy(sortBy);
        criteria.setDirection(direction);
        criteria.setPage(page);
        criteria.setSize(size);

        List<ProductResponse> products = productQueryService.getFilteredProducts(criteria);
        return ResponseEntity.ok(products);
    }

    @PostMapping("/parse")
    public ResponseEntity<PriceScanJob> createParsingTask(
            @RequestBody CreateParsingTaskRequest request
    ) {
        if (request == null || request.getUrl() == null || request.getUrl().isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        PriceScanJob task = new PriceScanJob();
        task.setUrl(request.getUrl().trim());
        task.setStatus(ParsingTaskStatus.NEW.toString());

        PriceScanJob saved = parsingTaskRepository.save(task);
        return ResponseEntity.ok(saved);
    }

    @GetMapping("/products")
    public Page<ProductResponse> getProducts(
            @PageableDefault(
                    size = 20,
                    sort = "publicationDate",
                    direction = Sort.Direction.DESC
            )
            Pageable pageable
    ) {
        Page<MarketItem> page = productRepository.findAll(pageable);

        List<ProductResponse> content = page.getContent().stream()
                .map(this::toProductResponse)
                .collect(Collectors.toList());

        return new PageImpl<>(content, pageable, page.getTotalElements());
    }

    @GetMapping("/products/filtered")
    public List<ProductResponse> getFilteredProducts(
            @RequestParam(name = "q", required = false) String query,
            @RequestParam(name = "minPrice", required = false) BigDecimal minPrice,
            @RequestParam(name = "maxPrice", required = false) BigDecimal maxPrice,
            @RequestParam(name = "sortBy", defaultValue = "PRICE") ItemSortField sortBy,
            @RequestParam(name = "direction", defaultValue = "DESC") SortOrder direction,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "20") int size
    ) {
        ItemFilterCriteria criteria = new ItemFilterCriteria();
        criteria.setQuery(query);
        criteria.setMinPrice(minPrice);
        criteria.setMaxPrice(maxPrice);
        criteria.setSortBy(sortBy);
        criteria.setDirection(direction);
        criteria.setPage(page);
        criteria.setSize(size);

        return productQueryService.getFilteredProducts(criteria);
    }

    /**
     * Эндпоинт для статистики приложения
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        long totalProducts = productRepository.count();
        long totalTasks = parsingTaskRepository.count();
        long completedTasks = parsingTaskRepository.findByStatus(ParsingTaskStatus.COMPLETED.toString()).size();
        long failedTasks = parsingTaskRepository.findByStatus(ParsingTaskStatus.FAILED.toString()).size();

        Map<String, Object> stats = Map.of(
                "totalProducts", totalProducts,
                "totalTasks", totalTasks,
                "completedTasks", completedTasks,
                "failedTasks", failedTasks,
                "status", "RUNNING"
        );

        return ResponseEntity.ok(stats);
    }

    /**
     * Health check эндпоинт
     */
    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("Price Parser Application is running! " + java.time.LocalDateTime.now());
    }

    /**
     * Эндпоинт для получения всех задач парсинга
     */
    @GetMapping("/tasks")
    public ResponseEntity<List<PriceScanJob>> getTasks() {
        List<PriceScanJob> tasks = parsingTaskRepository.findAll();
        return ResponseEntity.ok(tasks);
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
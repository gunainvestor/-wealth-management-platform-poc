package com.wealth.management.analytics.controller;

import com.wealth.management.analytics.dto.PerformanceMetricsDTO;
import com.wealth.management.analytics.service.PerformanceAnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.YearMonth;
import java.util.List;

/**
 * REST Controller for Performance Analytics
 */
@RestController
@RequestMapping("/api/analytics/performance")
@RequiredArgsConstructor
public class PerformanceAnalyticsController {
    private final PerformanceAnalyticsService performanceAnalyticsService;

    @PostMapping
    public ResponseEntity<PerformanceMetricsDTO> recordMetrics(@Valid @RequestBody PerformanceMetricsDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(performanceAnalyticsService.recordMetrics(dto));
    }

    @GetMapping("/{portfolioId}/period/{year}-{month}")
    public ResponseEntity<PerformanceMetricsDTO> getMetricsByPeriod(
            @PathVariable Long portfolioId,
            @PathVariable int year,
            @PathVariable int month) {
        YearMonth period = YearMonth.of(year, month);
        return ResponseEntity.ok(performanceAnalyticsService.getMetricsByPeriod(portfolioId, period));
    }

    @GetMapping("/{portfolioId}")
    public ResponseEntity<List<PerformanceMetricsDTO>> getPortfolioPerformance(@PathVariable Long portfolioId) {
        return ResponseEntity.ok(performanceAnalyticsService.getPortfolioPerformance(portfolioId));
    }

    @GetMapping("/client/{clientId}")
    public ResponseEntity<List<PerformanceMetricsDTO>> getClientPerformance(@PathVariable Long clientId) {
        return ResponseEntity.ok(performanceAnalyticsService.getClientPerformance(clientId));
    }

    @GetMapping("/{portfolioId}/latest-return")
    public ResponseEntity<?> getLatestMonthlyReturn(@PathVariable Long portfolioId) {
        return ResponseEntity.ok(performanceAnalyticsService.getLatestMonthlyReturn(portfolioId));
    }

    @GetMapping("/{portfolioId}/ytd-return")
    public ResponseEntity<?> getYTDReturn(@PathVariable Long portfolioId) {
        return ResponseEntity.ok(performanceAnalyticsService.getYTDReturn(portfolioId));
    }

    @GetMapping("/{portfolioId}/volatility")
    public ResponseEntity<?> getPortfolioVolatility(@PathVariable Long portfolioId) {
        return ResponseEntity.ok(performanceAnalyticsService.getPortfolioVolatility(portfolioId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PerformanceMetricsDTO> updateMetrics(
            @PathVariable Long id,
            @Valid @RequestBody PerformanceMetricsDTO dto) {
        return ResponseEntity.ok(performanceAnalyticsService.updateMetrics(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMetrics(@PathVariable Long id) {
        performanceAnalyticsService.deleteMetrics(id);
        return ResponseEntity.noContent().build();
    }
}

package com.wealth.management.analytics.service;

import com.wealth.management.analytics.dto.PerformanceMetricsDTO;
import com.wealth.management.analytics.entity.PerformanceMetrics;
import com.wealth.management.analytics.repository.PerformanceMetricsRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for portfolio performance analytics and metrics
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PerformanceAnalyticsService {
    private final PerformanceMetricsRepository performanceMetricsRepository;

    /**
     * Record performance metrics for a period
     */
    public PerformanceMetricsDTO recordMetrics(PerformanceMetricsDTO dto) {
        log.debug("Recording performance metrics for portfolio: {} period: {}", dto.getPortfolioId(), dto.getPeriod());
        PerformanceMetrics metrics = dto.toEntity();
        PerformanceMetrics saved = performanceMetricsRepository.save(metrics);
        log.info("Performance metrics recorded with ID: {}", saved.getId());
        return PerformanceMetricsDTO.fromEntity(saved);
    }

    /**
     * Get performance metrics by portfolio and period
     */
    public PerformanceMetricsDTO getMetricsByPeriod(Long portfolioId, YearMonth period) {
        return performanceMetricsRepository.findByPortfolioIdAndPeriod(portfolioId, period)
                .map(PerformanceMetricsDTO::fromEntity)
                .orElseThrow(() -> new RuntimeException("No metrics found for portfolio: " + portfolioId + " period: " + period));
    }

    /**
     * Get all performance metrics for portfolio (cached)
     */
    @Cacheable(value = "performanceMetrics", key = "#portfolioId")
    public List<PerformanceMetricsDTO> getPortfolioPerformance(Long portfolioId) {
        log.debug("Fetching performance metrics for portfolio: {}", portfolioId);
        return performanceMetricsRepository.findByPortfolioIdOrderByPeriodDesc(portfolioId)
                .stream()
                .map(PerformanceMetricsDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Get all performance metrics for client
     */
    public List<PerformanceMetricsDTO> getClientPerformance(Long clientId) {
        return performanceMetricsRepository.findByClientId(clientId)
                .stream()
                .map(PerformanceMetricsDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Get latest return for portfolio
     */
    public BigDecimal getLatestMonthlyReturn(Long portfolioId) {
        List<PerformanceMetrics> metrics = performanceMetricsRepository.findByPortfolioIdOrderByPeriodDesc(portfolioId);
        if (!metrics.isEmpty()) {
            return metrics.get(0).getMonthlyReturn();
        }
        return BigDecimal.ZERO;
    }

    /**
     * Get YTD return for portfolio
     */
    public BigDecimal getYTDReturn(Long portfolioId) {
        List<PerformanceMetrics> metrics = performanceMetricsRepository.findByPortfolioIdOrderByPeriodDesc(portfolioId);
        if (!metrics.isEmpty()) {
            return metrics.get(0).getYearToDateReturn();
        }
        return BigDecimal.ZERO;
    }

    /**
     * Get average return across all portfolios for period
     */
    public BigDecimal getAverageReturn(YearMonth period) {
        List<PerformanceMetrics> metrics = performanceMetricsRepository.findByPeriod(period);
        if (metrics.isEmpty()) {
            return BigDecimal.ZERO;
        }
        BigDecimal sum = metrics.stream()
                .map(PerformanceMetrics::getMonthlyReturn)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return sum.divide(new BigDecimal(metrics.size()), 4, java.math.RoundingMode.HALF_UP);
    }

    /**
     * Get volatility for portfolio
     */
    public BigDecimal getPortfolioVolatility(Long portfolioId) {
        List<PerformanceMetrics> metrics = performanceMetricsRepository.findByPortfolioIdOrderByPeriodDesc(portfolioId);
        if (metrics.isEmpty()) {
            return BigDecimal.ZERO;
        }
        PerformanceMetrics latest = metrics.get(0);
        return latest.getVolatility() != null ? latest.getVolatility() : BigDecimal.ZERO;
    }

    /**
     * Update performance metrics
     */
    public PerformanceMetricsDTO updateMetrics(Long id, PerformanceMetricsDTO dto) {
        log.debug("Updating performance metrics: {}", id);
        PerformanceMetrics metrics = performanceMetricsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Performance metrics not found: " + id));

        if (dto.getMonthlyReturn() != null) metrics.setMonthlyReturn(dto.getMonthlyReturn());
        if (dto.getYearToDateReturn() != null) metrics.setYearToDateReturn(dto.getYearToDateReturn());
        if (dto.getOneYearReturn() != null) metrics.setOneYearReturn(dto.getOneYearReturn());
        if (dto.getVolatility() != null) metrics.setVolatility(dto.getVolatility());
        if (dto.getSharpeRatio() != null) metrics.setSharpeRatio(dto.getSharpeRatio());

        PerformanceMetrics updated = performanceMetricsRepository.save(metrics);
        log.info("Performance metrics updated: {}", id);
        return PerformanceMetricsDTO.fromEntity(updated);
    }

    /**
     * Delete performance metrics
     */
    public void deleteMetrics(Long id) {
        log.debug("Deleting performance metrics: {}", id);
        performanceMetricsRepository.deleteById(id);
        log.info("Performance metrics deleted: {}", id);
    }
}

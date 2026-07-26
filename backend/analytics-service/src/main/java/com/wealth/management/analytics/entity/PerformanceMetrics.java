package com.wealth.management.analytics.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.YearMonth;

/**
 * Performance Metrics entity for portfolio performance analysis
 * Tracks returns, volatility, and other performance indicators
 */
@Entity
@Table(name = "performance_metrics")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PerformanceMetrics {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long portfolioId;

    @Column(nullable = false)
    private Long clientId;

    @Column(nullable = false)
    private YearMonth period; // YYYY-MM for monthly tracking

    @Column(nullable = false)
    private BigDecimal monthlyReturn; // Monthly return %

    @Column(nullable = false)
    private BigDecimal yearToDateReturn; // YTD return %

    @Column(nullable = false)
    private BigDecimal oneYearReturn;

    @Column
    private BigDecimal threeYearReturn;

    @Column
    private BigDecimal fiveYearReturn;

    @Column
    private BigDecimal volatility; // Standard deviation

    @Column
    private BigDecimal sharpeRatio; // Risk-adjusted return

    @Column(nullable = false)
    private BigDecimal totalValue;

    @Column
    private String benchmark; // S&P 500, etc.

    @Column
    private BigDecimal benchmarkReturn;
}

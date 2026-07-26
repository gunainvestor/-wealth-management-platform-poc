package com.wealth.management.analytics.dto;

import com.wealth.management.analytics.entity.PerformanceMetrics;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.YearMonth;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PerformanceMetricsDTO {
    private Long id;

    @NotNull(message = "Portfolio ID is required")
    private Long portfolioId;

    @NotNull(message = "Client ID is required")
    private Long clientId;

    @NotNull(message = "Period is required")
    private YearMonth period;

    private BigDecimal monthlyReturn;
    private BigDecimal yearToDateReturn;
    private BigDecimal oneYearReturn;
    private BigDecimal threeYearReturn;
    private BigDecimal fiveYearReturn;
    private BigDecimal volatility;
    private BigDecimal sharpeRatio;

    @NotNull(message = "Total value is required")
    @DecimalMin(value = "0.0", message = "Total value must be >= 0")
    private BigDecimal totalValue;

    private String benchmark;
    private BigDecimal benchmarkReturn;

    public static PerformanceMetricsDTO fromEntity(PerformanceMetrics metrics) {
        return new PerformanceMetricsDTO(
                metrics.getId(),
                metrics.getPortfolioId(),
                metrics.getClientId(),
                metrics.getPeriod(),
                metrics.getMonthlyReturn(),
                metrics.getYearToDateReturn(),
                metrics.getOneYearReturn(),
                metrics.getThreeYearReturn(),
                metrics.getFiveYearReturn(),
                metrics.getVolatility(),
                metrics.getSharpeRatio(),
                metrics.getTotalValue(),
                metrics.getBenchmark(),
                metrics.getBenchmarkReturn()
        );
    }

    public PerformanceMetrics toEntity() {
        return PerformanceMetrics.builder()
                .portfolioId(portfolioId)
                .clientId(clientId)
                .period(period)
                .monthlyReturn(monthlyReturn)
                .yearToDateReturn(yearToDateReturn)
                .oneYearReturn(oneYearReturn)
                .threeYearReturn(threeYearReturn)
                .fiveYearReturn(fiveYearReturn)
                .volatility(volatility)
                .sharpeRatio(sharpeRatio)
                .totalValue(totalValue)
                .benchmark(benchmark)
                .benchmarkReturn(benchmarkReturn)
                .build();
    }
}

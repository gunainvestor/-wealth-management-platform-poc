package com.wealth.management.portfolio.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PortfolioPerformanceDTO {
    private Long portfolioId;
    private BigDecimal totalValue;
    private BigDecimal previousValue;
    private BigDecimal gainLoss;
    private BigDecimal gainLossPercentage;
    private BigDecimal totalCostBasis;
    private BigDecimal totalUnrealizedGain;
}

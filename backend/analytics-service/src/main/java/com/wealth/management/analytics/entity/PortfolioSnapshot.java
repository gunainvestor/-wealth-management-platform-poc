package com.wealth.management.analytics.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Portfolio Snapshot entity for historical portfolio tracking
 * Captures portfolio state at specific point in time
 */
@Entity
@Table(name = "portfolio_snapshots")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PortfolioSnapshot {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long portfolioId;

    @Column(nullable = false)
    private Long clientId;

    @Column(nullable = false)
    private BigDecimal portfolioValue;

    @Column(nullable = false)
    private BigDecimal totalCostBasis;

    @Column(nullable = false)
    private BigDecimal totalGainLoss;

    @Column(nullable = false)
    private BigDecimal gainLossPercentage;

    @Column(length = 500)
    private String topHoldings; // JSON: comma-separated top 3 holdings

    @Column(nullable = false)
    private String assetAllocation; // JSON: allocation by class

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime snapshotDate;
}

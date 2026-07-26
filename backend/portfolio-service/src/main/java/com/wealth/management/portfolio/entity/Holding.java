package com.wealth.management.portfolio.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "holdings")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Holding {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long portfolioId;

    @Column(nullable = false)
    private String symbol;

    @Column(nullable = false)
    private BigDecimal quantity;

    @Column(nullable = false)
    private BigDecimal purchasePrice;

    @Column(nullable = false)
    private BigDecimal currentPrice;

    @Column(columnDefinition = "TEXT")
    private String assetClass; // EQUITY, FIXED_INCOME, CASH, COMMODITY, REAL_ESTATE

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public BigDecimal getCurrentValue() {
        return quantity.multiply(currentPrice);
    }

    public BigDecimal getCostBasis() {
        return quantity.multiply(purchasePrice);
    }

    public BigDecimal getGainLoss() {
        return getCurrentValue().subtract(getCostBasis());
    }

    public BigDecimal getGainLossPercentage() {
        if (getCostBasis().signum() == 0) {
            return BigDecimal.ZERO;
        }
        return getGainLoss().divide(getCostBasis(), 4, java.math.RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100));
    }
}

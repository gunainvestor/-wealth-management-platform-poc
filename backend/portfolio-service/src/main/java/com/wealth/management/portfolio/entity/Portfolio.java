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
@Table(name = "portfolios")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Portfolio {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long clientId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private BigDecimal totalValue;

    @Column(columnDefinition = "TEXT")
    private String targetAllocation; // JSON representation: { "EQUITY": 60, "FIXED_INCOME": 30, "CASH": 10 }

    @Column(columnDefinition = "TEXT")
    private String currentAllocation; // JSON representation updated periodically

    @Column(nullable = false)
    private BigDecimal lastRebalanceValue;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public Portfolio(Long clientId, String name, BigDecimal totalValue, String targetAllocation) {
        this.clientId = clientId;
        this.name = name;
        this.totalValue = totalValue;
        this.targetAllocation = targetAllocation;
        this.lastRebalanceValue = totalValue;
        this.currentAllocation = targetAllocation;
    }
}

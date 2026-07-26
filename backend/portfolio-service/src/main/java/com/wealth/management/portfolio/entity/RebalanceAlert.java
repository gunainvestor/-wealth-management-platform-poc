package com.wealth.management.portfolio.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "rebalance_alerts")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RebalanceAlert {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long portfolioId;

    @Column(nullable = false)
    private String assetClass; // Asset class that drifted

    @Column(nullable = false)
    private BigDecimal targetAllocationPct;

    @Column(nullable = false)
    private BigDecimal currentAllocationPct;

    @Column(nullable = false)
    private BigDecimal driftPct; // currentAllocationPct - targetAllocationPct

    @Column(nullable = false)
    private String severity; // LOW, MEDIUM, HIGH (drift > 5% = MEDIUM, > 10% = HIGH)

    @Column(nullable = false)
    private String status; // ACTIVE, RESOLVED, DISMISSED

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime lastCheckedAt;
}

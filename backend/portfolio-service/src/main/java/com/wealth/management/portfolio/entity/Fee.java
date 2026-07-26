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
@Table(name = "fees")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Fee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long portfolioId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FeeType feeType;

    @Column(nullable = false)
    private BigDecimal ratePct; // Annual percentage rate

    @Column(nullable = false)
    private BigDecimal annualAmount; // Fixed annual amount

    @Column(columnDefinition = "TEXT")
    private String description;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public enum FeeType {
        ADVISORY,      // Advisor management fee
        FUND,          // Mutual fund or ETF expense ratio
        TRANSACTION,   // Trading/transaction fees
        CUSTODIAL,     // Account custody fees
        PERFORMANCE    // Performance-based fees
    }
}

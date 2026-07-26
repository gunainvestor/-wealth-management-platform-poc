package com.wealth.management.analytics.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Client Segment entity for segmentation analytics
 * Groups clients by AUM, risk profile, product mix, etc.
 */
@Entity
@Table(name = "client_segments")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClientSegment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String segmentName; // High Net Worth, Mass Affluent, Growth, etc.

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private BigDecimal minAUM; // Minimum AUM for segment

    @Column(nullable = false)
    private BigDecimal maxAUM; // Maximum AUM for segment

    @Column(nullable = false)
    private Integer clientCount = 0; // Number of clients in segment

    @Column(nullable = false)
    private BigDecimal totalAUM = BigDecimal.ZERO; // Total AUM in segment

    @Column(nullable = false)
    private BigDecimal avgPortfolioValue; // Average portfolio value

    @Column(nullable = false)
    private BigDecimal avgReturn; // Average return in segment

    @Column(nullable = false)
    private String dominantRiskProfile; // CONSERVATIVE, MODERATE, AGGRESSIVE

    @Column(nullable = false)
    private String primaryStrategy; // Growth, Income, Tax-optimized, etc.

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;
}

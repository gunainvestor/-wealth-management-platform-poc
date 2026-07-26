package com.wealth.management.advisor.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Book of Business entity for advisor client relationships
 */
@Entity
@Table(name = "book_of_business")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookOfBusiness {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "advisor_id", nullable = false)
    private Advisor advisor;

    @Column(nullable = false)
    private Long clientId; // Reference to Client from client-service

    @Column(nullable = false)
    private Long portfolioId; // Reference to Portfolio from portfolio-service

    @Column(nullable = false)
    private BigDecimal portfolioValue; // Total portfolio AUM

    @Column(nullable = false)
    private String relationshipStatus; // ACTIVE, INACTIVE, AT_RISK

    @Column(nullable = false)
    private String riskProfile; // CONSERVATIVE, MODERATE, AGGRESSIVE

    @Column(length = 500)
    private String notes;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime lastReviewDate;
}

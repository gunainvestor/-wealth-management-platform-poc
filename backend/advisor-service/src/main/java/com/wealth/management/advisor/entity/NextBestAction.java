package com.wealth.management.advisor.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Next Best Action entity for prioritizing advisor recommendations
 * Prioritizes by: at-risk clients > off-track goals > rebalancing opportunities
 */
@Entity
@Table(name = "next_best_actions")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NextBestAction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "advisor_id", nullable = false)
    private Advisor advisor;

    @Column(nullable = false)
    private Long clientId;

    @Column(nullable = false)
    private Long portfolioId;

    @Column(nullable = false)
    private String actionType; // CLIENT_AT_RISK, GOAL_OFF_TRACK, PORTFOLIO_DRIFT, FEE_REVIEW, TAX_LOSS_HARVEST

    @Column(length = 500, nullable = false)
    private String description;

    @Column(nullable = false)
    private String priority; // CRITICAL, HIGH, MEDIUM, LOW

    @Column(nullable = false)
    private String status; // PENDING, IN_PROGRESS, COMPLETED, DEFERRED

    @Column(length = 1000)
    private String recommendedAction;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime targetDate; // By when this should be addressed

    @Column
    private LocalDateTime completedDate;
}

package com.wealth.management.advisor.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Advisor entity representing a wealth management advisor
 */
@Entity
@Table(name = "advisors")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Advisor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String firstName;

    @Column(nullable = false)
    private String lastName;

    @Column(nullable = false)
    private String licenseNumber; // Series 65, CFP, etc.

    @Column(nullable = false)
    private BigDecimal assetsUnderManagement = BigDecimal.ZERO; // Total AUM

    @Column(nullable = false)
    private Integer clientCount = 0; // Number of clients

    @Column(length = 500)
    private String specialization; // Investment strategy, tax planning, etc.

    @Column(nullable = false)
    private String status; // ACTIVE, INACTIVE, ON_LEAVE

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "advisor", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BookOfBusiness> bookOfBusiness;

    @OneToMany(mappedBy = "advisor", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<NextBestAction> nextBestActions;
}

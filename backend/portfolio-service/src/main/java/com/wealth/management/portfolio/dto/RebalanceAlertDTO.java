package com.wealth.management.portfolio.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RebalanceAlertDTO {
    private Long id;

    @NotNull(message = "Portfolio ID cannot be null")
    private Long portfolioId;

    private String assetClass;
    private BigDecimal targetAllocationPct;
    private BigDecimal currentAllocationPct;
    private BigDecimal driftPct;
    private String severity; // LOW, MEDIUM, HIGH
    private String status; // ACTIVE, RESOLVED, DISMISSED
}

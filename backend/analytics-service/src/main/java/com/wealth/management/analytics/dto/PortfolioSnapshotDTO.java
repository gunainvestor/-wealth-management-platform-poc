package com.wealth.management.analytics.dto;

import com.wealth.management.analytics.entity.PortfolioSnapshot;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PortfolioSnapshotDTO {
    private Long id;

    @NotNull(message = "Portfolio ID is required")
    private Long portfolioId;

    @NotNull(message = "Client ID is required")
    private Long clientId;

    @NotNull(message = "Portfolio value is required")
    @DecimalMin(value = "0.0", message = "Portfolio value must be >= 0")
    private BigDecimal portfolioValue;

    @NotNull(message = "Total cost basis is required")
    @DecimalMin(value = "0.0", message = "Cost basis must be >= 0")
    private BigDecimal totalCostBasis;

    private BigDecimal totalGainLoss;

    private BigDecimal gainLossPercentage;

    private String topHoldings;

    private String assetAllocation;

    private LocalDateTime snapshotDate;

    public static PortfolioSnapshotDTO fromEntity(PortfolioSnapshot snapshot) {
        return new PortfolioSnapshotDTO(
                snapshot.getId(),
                snapshot.getPortfolioId(),
                snapshot.getClientId(),
                snapshot.getPortfolioValue(),
                snapshot.getTotalCostBasis(),
                snapshot.getTotalGainLoss(),
                snapshot.getGainLossPercentage(),
                snapshot.getTopHoldings(),
                snapshot.getAssetAllocation(),
                snapshot.getSnapshotDate()
        );
    }

    public PortfolioSnapshot toEntity() {
        return PortfolioSnapshot.builder()
                .portfolioId(portfolioId)
                .clientId(clientId)
                .portfolioValue(portfolioValue)
                .totalCostBasis(totalCostBasis)
                .totalGainLoss(totalGainLoss)
                .gainLossPercentage(gainLossPercentage)
                .topHoldings(topHoldings)
                .assetAllocation(assetAllocation)
                .build();
    }
}

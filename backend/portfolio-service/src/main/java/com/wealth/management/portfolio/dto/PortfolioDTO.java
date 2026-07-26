package com.wealth.management.portfolio.dto;

import com.wealth.management.portfolio.entity.Portfolio;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PortfolioDTO {
    private Long id;

    @NotNull(message = "Client ID cannot be null")
    private Long clientId;

    @NotBlank(message = "Portfolio name is required")
    private String name;

    @NotNull(message = "Total value is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Total value must be greater than 0")
    private BigDecimal totalValue;

    @NotBlank(message = "Target allocation is required")
    private String targetAllocation; // JSON

    private String currentAllocation; // JSON

    public static PortfolioDTO fromEntity(Portfolio portfolio) {
        return new PortfolioDTO(
                portfolio.getId(),
                portfolio.getClientId(),
                portfolio.getName(),
                portfolio.getTotalValue(),
                portfolio.getTargetAllocation(),
                portfolio.getCurrentAllocation()
        );
    }

    public Portfolio toEntity() {
        return new Portfolio(clientId, name, totalValue, targetAllocation);
    }
}

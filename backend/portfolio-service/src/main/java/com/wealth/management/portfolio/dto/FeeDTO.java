package com.wealth.management.portfolio.dto;

import com.wealth.management.portfolio.entity.Fee;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FeeDTO {
    private Long id;

    @NotNull(message = "Portfolio ID cannot be null")
    private Long portfolioId;

    @NotNull(message = "Fee type is required")
    private Fee.FeeType feeType;

    @NotNull(message = "Rate percentage is required")
    @DecimalMin(value = "0.0", message = "Rate must be >= 0")
    @DecimalMax(value = "100.0", message = "Rate must be <= 100")
    private BigDecimal ratePct;

    @NotNull(message = "Annual amount is required")
    @DecimalMin(value = "0.0", message = "Annual amount must be >= 0")
    private BigDecimal annualAmount;

    private String description;

    public static FeeDTO fromEntity(Fee fee) {
        return new FeeDTO(
                fee.getId(),
                fee.getPortfolioId(),
                fee.getFeeType(),
                fee.getRatePct(),
                fee.getAnnualAmount(),
                fee.getDescription()
        );
    }

    public Fee toEntity() {
        return new Fee(null, portfolioId, feeType, ratePct, annualAmount, description, null, null);
    }
}

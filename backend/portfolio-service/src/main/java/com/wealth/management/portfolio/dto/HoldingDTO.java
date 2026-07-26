package com.wealth.management.portfolio.dto;

import com.wealth.management.portfolio.entity.Holding;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HoldingDTO {
    private Long id;

    @NotNull(message = "Portfolio ID cannot be null")
    private Long portfolioId;

    @NotBlank(message = "Symbol is required")
    @Pattern(regexp = "^[A-Z0-9]{1,10}$", message = "Symbol must be uppercase alphanumeric (1-10 chars)")
    private String symbol;

    @NotNull(message = "Quantity is required")
    @DecimalMin(value = "0.0001", message = "Quantity must be greater than 0")
    private BigDecimal quantity;

    @NotNull(message = "Purchase price is required")
    @DecimalMin(value = "0.01", message = "Purchase price must be greater than 0")
    private BigDecimal purchasePrice;

    @NotNull(message = "Current price is required")
    @DecimalMin(value = "0.01", message = "Current price must be greater than 0")
    private BigDecimal currentPrice;

    @NotBlank(message = "Asset class is required")
    private String assetClass;

    private BigDecimal currentValue;
    private BigDecimal gainLoss;
    private BigDecimal gainLossPercentage;

    public static HoldingDTO fromEntity(Holding holding) {
        HoldingDTO dto = new HoldingDTO();
        dto.setId(holding.getId());
        dto.setPortfolioId(holding.getPortfolioId());
        dto.setSymbol(holding.getSymbol());
        dto.setQuantity(holding.getQuantity());
        dto.setPurchasePrice(holding.getPurchasePrice());
        dto.setCurrentPrice(holding.getCurrentPrice());
        dto.setAssetClass(holding.getAssetClass());
        dto.setCurrentValue(holding.getCurrentValue());
        dto.setGainLoss(holding.getGainLoss());
        dto.setGainLossPercentage(holding.getGainLossPercentage());
        return dto;
    }

    public Holding toEntity() {
        return new Holding(null, portfolioId, symbol, quantity, purchasePrice, currentPrice, assetClass, null, null);
    }
}

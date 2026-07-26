package com.wealth.management.advisor.dto;

import com.wealth.management.advisor.entity.BookOfBusiness;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookOfBusinessDTO {
    private Long id;

    @NotNull(message = "Advisor ID is required")
    private Long advisorId;

    @NotNull(message = "Client ID is required")
    private Long clientId;

    @NotNull(message = "Portfolio ID is required")
    private Long portfolioId;

    @NotNull(message = "Portfolio value is required")
    @DecimalMin(value = "0.0", message = "Portfolio value must be >= 0")
    private BigDecimal portfolioValue;

    @NotBlank(message = "Relationship status is required")
    private String relationshipStatus;

    @NotBlank(message = "Risk profile is required")
    private String riskProfile;

    private String notes;

    public static BookOfBusinessDTO fromEntity(BookOfBusiness bob) {
        return new BookOfBusinessDTO(
                bob.getId(),
                bob.getAdvisor().getId(),
                bob.getClientId(),
                bob.getPortfolioId(),
                bob.getPortfolioValue(),
                bob.getRelationshipStatus(),
                bob.getRiskProfile(),
                bob.getNotes()
        );
    }

    public BookOfBusiness toEntity() {
        BookOfBusiness bob = new BookOfBusiness();
        bob.setClientId(clientId);
        bob.setPortfolioId(portfolioId);
        bob.setPortfolioValue(portfolioValue);
        bob.setRelationshipStatus(relationshipStatus);
        bob.setRiskProfile(riskProfile);
        bob.setNotes(notes);
        return bob;
    }
}

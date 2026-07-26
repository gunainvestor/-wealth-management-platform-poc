package com.wealth.management.advisor.dto;

import com.wealth.management.advisor.entity.NextBestAction;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NextBestActionDTO {
    private Long id;

    @NotNull(message = "Advisor ID is required")
    private Long advisorId;

    @NotNull(message = "Client ID is required")
    private Long clientId;

    @NotNull(message = "Portfolio ID is required")
    private Long portfolioId;

    @NotBlank(message = "Action type is required")
    private String actionType;

    @NotBlank(message = "Description is required")
    @Size(max = 500, message = "Description must be <= 500 characters")
    private String description;

    @NotBlank(message = "Priority is required")
    private String priority;

    @NotBlank(message = "Status is required")
    private String status;

    private String recommendedAction;

    @NotNull(message = "Target date is required")
    private LocalDateTime targetDate;

    private LocalDateTime completedDate;

    public static NextBestActionDTO fromEntity(NextBestAction action) {
        return new NextBestActionDTO(
                action.getId(),
                action.getAdvisor().getId(),
                action.getClientId(),
                action.getPortfolioId(),
                action.getActionType(),
                action.getDescription(),
                action.getPriority(),
                action.getStatus(),
                action.getRecommendedAction(),
                action.getTargetDate(),
                action.getCompletedDate()
        );
    }

    public NextBestAction toEntity() {
        return NextBestAction.builder()
                .clientId(clientId)
                .portfolioId(portfolioId)
                .actionType(actionType)
                .description(description)
                .priority(priority)
                .status(status)
                .recommendedAction(recommendedAction)
                .targetDate(targetDate)
                .completedDate(completedDate)
                .build();
    }
}

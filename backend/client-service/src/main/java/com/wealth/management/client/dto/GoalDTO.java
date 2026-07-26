package com.wealth.management.client.dto;

import com.wealth.management.client.entity.Goal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Goal Data Transfer Object for API requests and responses.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GoalDTO {
    
    private Long id;

    @NotNull(message = "Client ID is required")
    private Long clientId;

    @NotBlank(message = "Goal type is required")
    private String type;

    @NotBlank(message = "Goal name is required")
    private String name;

    private String description;

    @NotNull(message = "Target amount is required")
    @DecimalMin(value = "0", message = "Target amount cannot be negative")
    private BigDecimal targetAmount;

    @NotNull(message = "Target date is required")
    @FutureOrPresent(message = "Target date should be in the future or today")
    private LocalDate targetDate;

    @DecimalMin(value = "0", message = "Current amount cannot be negative")
    private BigDecimal currentAmount = BigDecimal.ZERO;

    @DecimalMin(value = "0", message = "Monthly contribution cannot be negative")
    private BigDecimal monthlyContribution = BigDecimal.ZERO;

    private String onTrackStatus;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    public static GoalDTO fromEntity(Goal goal) {
        return GoalDTO.builder()
                .id(goal.getId())
                .clientId(goal.getClientId())
                .type(goal.getType().name())
                .name(goal.getName())
                .description(goal.getDescription())
                .targetAmount(goal.getTargetAmount())
                .targetDate(goal.getTargetDate())
                .currentAmount(goal.getCurrentAmount())
                .monthlyContribution(goal.getMonthlyContribution())
                .onTrackStatus(goal.getOnTrackStatus().name())
                .createdAt(goal.getCreatedAt())
                .updatedAt(goal.getUpdatedAt())
                .build();
    }
}

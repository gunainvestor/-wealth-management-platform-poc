package com.wealth.management.client.dto;

import com.wealth.management.client.entity.Household;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * Household Data Transfer Object for API requests and responses.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HouseholdDTO {
    
    private Long id;

    @NotBlank(message = "Household name is required")
    private String name;

    private String description;

    @NotNull(message = "Primary advisor ID is required")
    private Long primaryAdvisorId;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    public static HouseholdDTO fromEntity(Household household) {
        return HouseholdDTO.builder()
                .id(household.getId())
                .name(household.getName())
                .description(household.getDescription())
                .primaryAdvisorId(household.getPrimaryAdvisorId())
                .createdAt(household.getCreatedAt())
                .updatedAt(household.getUpdatedAt())
                .build();
    }
}

package com.wealth.management.client.dto;

import com.wealth.management.client.entity.Client;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Client Data Transfer Object for API requests and responses.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClientDTO {
    
    private Long id;

    @NotBlank(message = "Client name is required")
    private String name;

    @NotBlank(message = "Client email is required")
    @Email(message = "Client email should be valid")
    private String email;

    @Pattern(regexp = "^[+]?[0-9]{10,}$", message = "Phone number should be valid")
    private String phone;

    @NotNull(message = "Risk profile is required")
    private String riskProfile;

    @NotNull(message = "Net worth is required")
    @DecimalMin(value = "0", message = "Net worth cannot be negative")
    private BigDecimal netWorth;

    private Long advisorId;

    private Long householdId;

    private LocalDateTime lastReviewDate;

    private String status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    public static ClientDTO fromEntity(Client client) {
        return ClientDTO.builder()
                .id(client.getId())
                .name(client.getName())
                .email(client.getEmail())
                .phone(client.getPhone())
                .riskProfile(client.getRiskProfile().name())
                .netWorth(client.getNetWorth())
                .advisorId(client.getAdvisorId())
                .householdId(client.getHouseholdId())
                .lastReviewDate(client.getLastReviewDate())
                .status(client.getStatus().name())
                .createdAt(client.getCreatedAt())
                .updatedAt(client.getUpdatedAt())
                .build();
    }
}

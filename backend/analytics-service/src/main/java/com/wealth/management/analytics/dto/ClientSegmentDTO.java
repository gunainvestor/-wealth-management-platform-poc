package com.wealth.management.analytics.dto;

import com.wealth.management.analytics.entity.ClientSegment;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClientSegmentDTO {
    private Long id;

    @NotBlank(message = "Segment name is required")
    private String segmentName;

    @NotBlank(message = "Description is required")
    private String description;

    @NotNull(message = "Min AUM is required")
    @DecimalMin(value = "0.0", message = "Min AUM must be >= 0")
    private BigDecimal minAUM;

    @NotNull(message = "Max AUM is required")
    @DecimalMin(value = "0.0", message = "Max AUM must be >= 0")
    private BigDecimal maxAUM;

    private Integer clientCount;
    private BigDecimal totalAUM;
    private BigDecimal avgPortfolioValue;
    private BigDecimal avgReturn;

    @NotBlank(message = "Dominant risk profile is required")
    private String dominantRiskProfile;

    @NotBlank(message = "Primary strategy is required")
    private String primaryStrategy;

    public static ClientSegmentDTO fromEntity(ClientSegment segment) {
        return new ClientSegmentDTO(
                segment.getId(),
                segment.getSegmentName(),
                segment.getDescription(),
                segment.getMinAUM(),
                segment.getMaxAUM(),
                segment.getClientCount(),
                segment.getTotalAUM(),
                segment.getAvgPortfolioValue(),
                segment.getAvgReturn(),
                segment.getDominantRiskProfile(),
                segment.getPrimaryStrategy()
        );
    }

    public ClientSegment toEntity() {
        return ClientSegment.builder()
                .segmentName(segmentName)
                .description(description)
                .minAUM(minAUM)
                .maxAUM(maxAUM)
                .clientCount(clientCount != null ? clientCount : 0)
                .totalAUM(totalAUM != null ? totalAUM : BigDecimal.ZERO)
                .avgPortfolioValue(avgPortfolioValue)
                .avgReturn(avgReturn)
                .dominantRiskProfile(dominantRiskProfile)
                .primaryStrategy(primaryStrategy)
                .build();
    }
}

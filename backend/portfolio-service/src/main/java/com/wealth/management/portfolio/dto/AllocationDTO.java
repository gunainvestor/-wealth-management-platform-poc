package com.wealth.management.portfolio.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AllocationDTO {
    private Long portfolioId;
    private Map<String, Double> targetAllocation;
    private Map<String, Double> currentAllocation;
    private Map<String, Double> drift; // current - target (can be negative)
}

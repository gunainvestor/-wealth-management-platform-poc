package com.wealth.management.portfolio.service;

import com.wealth.management.common.exception.ResourceNotFoundException;
import com.wealth.management.portfolio.dto.AllocationDTO;
import com.wealth.management.portfolio.dto.RebalanceAlertDTO;
import com.wealth.management.portfolio.entity.Holding;
import com.wealth.management.portfolio.entity.Portfolio;
import com.wealth.management.portfolio.entity.RebalanceAlert;
import com.wealth.management.portfolio.repository.PortfolioRepository;
import com.wealth.management.portfolio.repository.RebalanceAlertRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class RebalanceAlertService {
    private final RebalanceAlertRepository alertRepository;
    private final PortfolioRepository portfolioRepository;
    private final HoldingService holdingService;

    public RebalanceAlertService(RebalanceAlertRepository alertRepository,
                                PortfolioRepository portfolioRepository,
                                HoldingService holdingService) {
        this.alertRepository = alertRepository;
        this.portfolioRepository = portfolioRepository;
        this.holdingService = holdingService;
    }

    @Transactional
    public void checkAndCreateAlerts(Long portfolioId) {
        Portfolio portfolio = portfolioRepository.findById(portfolioId)
                .orElseThrow(() -> new ResourceNotFoundException("Portfolio not found: " + portfolioId));

        AllocationDTO allocation = calculateAllocation(portfolioId);

        // Mark previous active alerts as resolved if drift is now within tolerance
        List<RebalanceAlert> activeAlerts = alertRepository.findByPortfolioIdAndStatus(portfolioId, "ACTIVE");
        activeAlerts.forEach(alert -> {
            Double currentDrift = allocation.getDrift().getOrDefault(alert.getAssetClass(), 0.0);
            if (Math.abs(currentDrift) < 5.0) { // Within 5% tolerance
                alert.setStatus("RESOLVED");
                alertRepository.save(alert);
            }
        });

        // Create new alerts for drifts exceeding thresholds
        allocation.getDrift().forEach((assetClass, driftPct) -> {
            if (Math.abs(driftPct) >= 5.0) { // Alert threshold: 5% drift
                String severity = Math.abs(driftPct) >= 10.0 ? "HIGH" : "MEDIUM";

                // Check if alert already exists
                boolean exists = activeAlerts.stream()
                        .anyMatch(a -> a.getAssetClass().equals(assetClass));

                if (!exists) {
                    RebalanceAlert alert = new RebalanceAlert();
                    alert.setPortfolioId(portfolioId);
                    alert.setAssetClass(assetClass);
                    alert.setTargetAllocationPct(BigDecimal.valueOf(allocation.getTargetAllocation().getOrDefault(assetClass, 0.0)));
                    alert.setCurrentAllocationPct(BigDecimal.valueOf(allocation.getCurrentAllocation().getOrDefault(assetClass, 0.0)));
                    alert.setDriftPct(BigDecimal.valueOf(driftPct));
                    alert.setSeverity(severity);
                    alert.setStatus("ACTIVE");
                    alert.setLastCheckedAt(LocalDateTime.now());

                    alertRepository.save(alert);
                }
            }
        });
    }

    public AllocationDTO calculateAllocation(Long portfolioId) {
        Portfolio portfolio = portfolioRepository.findById(portfolioId)
                .orElseThrow(() -> new ResourceNotFoundException("Portfolio not found: " + portfolioId));

        List<Holding> holdings = holdingService.getHoldingsByPortfolioEntity(portfolioId);

        // Calculate total portfolio value
        BigDecimal totalValue = holdings.stream()
                .map(h -> h.getCurrentValue())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Calculate current allocation by asset class
        Map<String, Double> currentAllocation = new HashMap<>();
        holdings.stream()
                .collect(Collectors.groupingBy(Holding::getAssetClass,
                        Collectors.reducing(BigDecimal.ZERO,
                                Holding::getCurrentValue,
                                BigDecimal::add)))
                .forEach((assetClass, value) -> {
                    if (totalValue.signum() > 0) {
                        double pct = value.divide(totalValue, 4, RoundingMode.HALF_UP)
                                .multiply(BigDecimal.valueOf(100)).doubleValue();
                        currentAllocation.put(assetClass, pct);
                    }
                });

        // Parse target allocation from portfolio
        Map<String, Double> targetAllocation = parseAllocationJson(portfolio.getTargetAllocation());

        // Calculate drift
        Map<String, Double> drift = new HashMap<>();
        Set<String> allAssetClasses = new HashSet<>();
        allAssetClasses.addAll(targetAllocation.keySet());
        allAssetClasses.addAll(currentAllocation.keySet());

        allAssetClasses.forEach(assetClass -> {
            double target = targetAllocation.getOrDefault(assetClass, 0.0);
            double current = currentAllocation.getOrDefault(assetClass, 0.0);
            drift.put(assetClass, current - target);
        });

        // Update portfolio current allocation
        portfolio.setCurrentAllocation(toJson(currentAllocation));
        portfolioRepository.save(portfolio);

        AllocationDTO dto = new AllocationDTO();
        dto.setPortfolioId(portfolioId);
        dto.setTargetAllocation(targetAllocation);
        dto.setCurrentAllocation(currentAllocation);
        dto.setDrift(drift);

        return dto;
    }

    public AllocationDTO getAllocation(Long portfolioId) {
        return calculateAllocation(portfolioId);
    }

    public List<RebalanceAlertDTO> getAlerts(Long portfolioId) {
        return alertRepository.findByPortfolioId(portfolioId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<RebalanceAlertDTO> getActiveAlerts(Long portfolioId) {
        return alertRepository.findByPortfolioIdAndStatus(portfolioId, "ACTIVE")
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<RebalanceAlertDTO> getHighSeverityAlerts(Long portfolioId) {
        return alertRepository.findByPortfolioIdAndSeverity(portfolioId, "HIGH")
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    private Map<String, Double> parseAllocationJson(String json) {
        Map<String, Double> allocation = new HashMap<>();
        if (json == null || json.isEmpty()) {
            return allocation;
        }

        try {
            // Simple JSON parsing: assume format { "EQUITY": 60, "FIXED_INCOME": 30, "CASH": 10 }
            String cleaned = json.replaceAll("[{}\\s]", "");
            String[] pairs = cleaned.split(",");
            for (String pair : pairs) {
                String[] kv = pair.split(":");
                if (kv.length == 2) {
                    String key = kv[0].replaceAll("\"", "").trim();
                    Double value = Double.parseDouble(kv[1].trim());
                    allocation.put(key, value);
                }
            }
        } catch (Exception e) {
            // Return empty map on parse error
        }

        return allocation;
    }

    private String toJson(Map<String, Double> map) {
        StringBuilder json = new StringBuilder("{");
        map.forEach((k, v) -> {
            if (json.length() > 1) json.append(", ");
            json.append("\"").append(k).append("\": ").append(v);
        });
        json.append("}");
        return json.toString();
    }

    private RebalanceAlertDTO toDTO(RebalanceAlert alert) {
        return new RebalanceAlertDTO(
                alert.getId(),
                alert.getPortfolioId(),
                alert.getAssetClass(),
                alert.getTargetAllocationPct(),
                alert.getCurrentAllocationPct(),
                alert.getDriftPct(),
                alert.getSeverity(),
                alert.getStatus()
        );
    }
}

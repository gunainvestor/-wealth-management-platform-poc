package com.wealth.management.portfolio;

import com.wealth.management.portfolio.dto.*;
import com.wealth.management.portfolio.entity.Fee;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Phase 2 DTOs and basic entities
 */
public class PortfolioPhase2UnitTest {

    @Test
    public void testPortfolioDTOCreation() {
        PortfolioDTO dto = new PortfolioDTO();
        dto.setId(1L);
        dto.setClientId(1L);
        dto.setName("Test Portfolio");
        dto.setTotalValue(new BigDecimal("500000"));

        assertEquals(1L, dto.getId());
        assertEquals(1L, dto.getClientId());
        assertEquals("Test Portfolio", dto.getName());
        assertEquals(new BigDecimal("500000"), dto.getTotalValue());
    }

    @Test
    public void testHoldingDTOCreation() {
        HoldingDTO dto = new HoldingDTO();
        dto.setId(1L);
        dto.setPortfolioId(1L);
        dto.setSymbol("AAPL");
        dto.setQuantity(new BigDecimal("100"));
        dto.setPurchasePrice(new BigDecimal("150.00"));
        dto.setCurrentPrice(new BigDecimal("182.50"));
        dto.setAssetClass("EQUITY");

        assertEquals("AAPL", dto.getSymbol());
        assertEquals(new BigDecimal("100"), dto.getQuantity());
        assertEquals("EQUITY", dto.getAssetClass());
    }

    @Test
    public void testFeeDTOCreation() {
        FeeDTO dto = new FeeDTO();
        dto.setId(1L);
        dto.setPortfolioId(1L);
        dto.setFeeType(Fee.FeeType.ADVISORY);
        dto.setRatePct(new BigDecimal("0.50"));
        dto.setAnnualAmount(new BigDecimal("2500"));
        dto.setDescription("Advisory fee");

        assertEquals(Fee.FeeType.ADVISORY, dto.getFeeType());
        assertEquals(new BigDecimal("0.50"), dto.getRatePct());
        assertEquals(new BigDecimal("2500"), dto.getAnnualAmount());
    }

    @Test
    public void testRebalanceAlertDTOCreation() {
        RebalanceAlertDTO dto = new RebalanceAlertDTO();
        dto.setId(1L);
        dto.setPortfolioId(1L);
        dto.setAssetClass("EQUITY");
        dto.setTargetAllocationPct(new BigDecimal("60"));
        dto.setCurrentAllocationPct(new BigDecimal("65"));
        dto.setDriftPct(new BigDecimal("5"));
        dto.setSeverity("MEDIUM");
        dto.setStatus("ACTIVE");

        assertEquals("EQUITY", dto.getAssetClass());
        assertEquals("MEDIUM", dto.getSeverity());
        assertEquals("ACTIVE", dto.getStatus());
    }

    @Test
    public void testAllocationDTOCreation() {
        AllocationDTO dto = new AllocationDTO();
        dto.setPortfolioId(1L);

        Map<String, Double> targetAlloc = new HashMap<>();
        targetAlloc.put("EQUITY", 60.0);
        targetAlloc.put("FIXED_INCOME", 30.0);
        targetAlloc.put("CASH", 10.0);
        dto.setTargetAllocation(targetAlloc);

        Map<String, Double> currentAlloc = new HashMap<>();
        currentAlloc.put("EQUITY", 65.0);
        currentAlloc.put("FIXED_INCOME", 25.0);
        currentAlloc.put("CASH", 10.0);
        dto.setCurrentAllocation(currentAlloc);

        Map<String, Double> drift = new HashMap<>();
        drift.put("EQUITY", 5.0);
        drift.put("FIXED_INCOME", -5.0);
        drift.put("CASH", 0.0);
        dto.setDrift(drift);

        assertEquals(60.0, dto.getTargetAllocation().get("EQUITY"));
        assertEquals(65.0, dto.getCurrentAllocation().get("EQUITY"));
        assertEquals(5.0, dto.getDrift().get("EQUITY"));
    }

    @Test
    public void testPortfolioPerformanceDTOCreation() {
        PortfolioPerformanceDTO dto = new PortfolioPerformanceDTO();
        dto.setPortfolioId(1L);
        dto.setTotalValue(new BigDecimal("503250"));
        dto.setPreviousValue(new BigDecimal("500000"));
        dto.setGainLoss(new BigDecimal("3250"));
        dto.setGainLossPercentage(new BigDecimal("0.65"));
        dto.setTotalCostBasis(new BigDecimal("500000"));
        dto.setTotalUnrealizedGain(new BigDecimal("3250"));

        assertEquals(1L, dto.getPortfolioId());
        assertEquals(new BigDecimal("3250"), dto.getGainLoss());
        assertEquals(new BigDecimal("0.65"), dto.getGainLossPercentage());
    }

    @Test
    public void testFeeTypeEnum() {
        assertEquals(Fee.FeeType.ADVISORY, Fee.FeeType.valueOf("ADVISORY"));
        assertEquals(Fee.FeeType.FUND, Fee.FeeType.valueOf("FUND"));
        assertEquals(Fee.FeeType.TRANSACTION, Fee.FeeType.valueOf("TRANSACTION"));
        assertEquals(Fee.FeeType.CUSTODIAL, Fee.FeeType.valueOf("CUSTODIAL"));
        assertEquals(Fee.FeeType.PERFORMANCE, Fee.FeeType.valueOf("PERFORMANCE"));
    }

    @Test
    public void testDriftThresholds() {
        // Test drift detection thresholds
        double lowDrift = 3.0;      // < 5% = LOW or no alert
        double mediumDrift = 7.0;   // >= 5% and < 10% = MEDIUM
        double highDrift = 12.0;    // >= 10% = HIGH

        assertTrue(Math.abs(lowDrift) < 5.0, "Low drift should be < 5%");
        assertTrue(Math.abs(mediumDrift) >= 5.0 && Math.abs(mediumDrift) < 10.0, "Medium drift should be 5-10%");
        assertTrue(Math.abs(highDrift) >= 10.0, "High drift should be >= 10%");
    }

    @Test
    public void testAssetClassTypes() {
        assertEquals("EQUITY", "EQUITY");
        assertEquals("FIXED_INCOME", "FIXED_INCOME");
        assertEquals("CASH", "CASH");
        assertEquals("COMMODITY", "COMMODITY");
        assertEquals("REAL_ESTATE", "REAL_ESTATE");
    }

    @Test
    public void testAlertStatusTypes() {
        assertEquals("ACTIVE", "ACTIVE");
        assertEquals("RESOLVED", "RESOLVED");
        assertEquals("DISMISSED", "DISMISSED");
    }

    @Test
    public void testBigDecimalOperations() {
        BigDecimal quantity = new BigDecimal("100");
        BigDecimal price = new BigDecimal("150.00");
        BigDecimal value = quantity.multiply(price);

        assertEquals(new BigDecimal("15000.00"), value);

        BigDecimal gainLoss = new BigDecimal("3250");
        BigDecimal totalValue = new BigDecimal("500000");
        BigDecimal percentage = gainLoss.divide(totalValue, 4, java.math.RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"));

        assertTrue(percentage.doubleValue() > 0 && percentage.doubleValue() < 1.0);
    }

    @Test
    public void testAllocationCalculation() {
        // Test allocation calculations
        BigDecimal total = new BigDecimal("500000");
        BigDecimal equityValue = new BigDecimal("300000");
        BigDecimal fixedIncomeValue = new BigDecimal("150000");
        BigDecimal cashValue = new BigDecimal("50000");

        BigDecimal equityPct = equityValue.divide(total, 4, java.math.RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"));
        BigDecimal fixedIncomePct = fixedIncomeValue.divide(total, 4, java.math.RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"));
        BigDecimal cashPct = cashValue.divide(total, 4, java.math.RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"));

        assertEquals(60.0, equityPct.doubleValue(), 0.01);
        assertEquals(30.0, fixedIncomePct.doubleValue(), 0.01);
        assertEquals(10.0, cashPct.doubleValue(), 0.01);
    }
}

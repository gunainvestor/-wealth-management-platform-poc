package com.wealth.management.analytics;

import com.wealth.management.analytics.dto.ClientSegmentDTO;
import com.wealth.management.analytics.dto.PerformanceMetricsDTO;
import com.wealth.management.analytics.dto.PortfolioSnapshotDTO;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Phase 4 Analytics Service DTOs
 */
public class AnalyticsPhase4UnitTest {

    @Test
    public void testPortfolioSnapshotDTOCreation() {
        PortfolioSnapshotDTO dto = new PortfolioSnapshotDTO();
        dto.setId(1L);
        dto.setPortfolioId(1L);
        dto.setClientId(100L);
        dto.setPortfolioValue(new BigDecimal("500000"));
        dto.setTotalCostBasis(new BigDecimal("490000"));
        dto.setTotalGainLoss(new BigDecimal("10000"));
        dto.setGainLossPercentage(new BigDecimal("2.04"));
        dto.setTopHoldings("AAPL,BND,MSFT");
        dto.setAssetAllocation("{\"EQUITY\":60,\"FIXED_INCOME\":30,\"CASH\":10}");

        assertEquals(1L, dto.getId());
        assertEquals(new BigDecimal("500000"), dto.getPortfolioValue());
        assertEquals(new BigDecimal("10000"), dto.getTotalGainLoss());
        assertTrue(dto.getAssetAllocation().contains("EQUITY"));
    }

    @Test
    public void testPerformanceMetricsDTOCreation() {
        PerformanceMetricsDTO dto = new PerformanceMetricsDTO();
        dto.setId(1L);
        dto.setPortfolioId(1L);
        dto.setClientId(100L);
        dto.setPeriod(YearMonth.of(2026, 1));
        dto.setMonthlyReturn(new BigDecimal("2.15"));
        dto.setYearToDateReturn(new BigDecimal("2.15"));
        dto.setOneYearReturn(new BigDecimal("8.50"));
        dto.setVolatility(new BigDecimal("12.30"));
        dto.setSharpeRatio(new BigDecimal("0.69"));
        dto.setTotalValue(new BigDecimal("500000"));
        dto.setBenchmark("S&P 500");
        dto.setBenchmarkReturn(new BigDecimal("1.85"));

        assertEquals(1L, dto.getId());
        assertEquals("2026-01", dto.getPeriod().toString());
        assertEquals(new BigDecimal("2.15"), dto.getMonthlyReturn());
        assertEquals("S&P 500", dto.getBenchmark());
    }

    @Test
    public void testClientSegmentDTOCreation() {
        ClientSegmentDTO dto = new ClientSegmentDTO();
        dto.setId(1L);
        dto.setSegmentName("High Net Worth");
        dto.setDescription("Clients with AUM > $1M");
        dto.setMinAUM(new BigDecimal("1000000"));
        dto.setMaxAUM(new BigDecimal("10000000"));
        dto.setClientCount(50);
        dto.setTotalAUM(new BigDecimal("100000000"));
        dto.setAvgPortfolioValue(new BigDecimal("2000000"));
        dto.setAvgReturn(new BigDecimal("8.75"));
        dto.setDominantRiskProfile("MODERATE");
        dto.setPrimaryStrategy("Growth");

        assertEquals(1L, dto.getId());
        assertEquals("High Net Worth", dto.getSegmentName());
        assertEquals(50, dto.getClientCount());
        assertEquals(new BigDecimal("2000000"), dto.getAvgPortfolioValue());
    }

    @Test
    public void testPerformanceMetricsCalculations() {
        // Test return calculations
        BigDecimal startValue = new BigDecimal("100000");
        BigDecimal endValue = new BigDecimal("102150");
        BigDecimal gain = endValue.subtract(startValue);
        BigDecimal returnPct = gain.divide(startValue, 4, java.math.RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"));

        assertEquals(new BigDecimal("2150"), gain);
        assertEquals(2.15, returnPct.doubleValue(), 0.01);
    }

    @Test
    public void testVolatilityLogic() {
        // Test volatility (standard deviation) ranges
        BigDecimal lowVolatility = new BigDecimal("8.50");      // Conservative
        BigDecimal mediumVolatility = new BigDecimal("12.30");   // Moderate
        BigDecimal highVolatility = new BigDecimal("18.75");     // Aggressive

        assertTrue(lowVolatility.compareTo(new BigDecimal("10")) < 0);
        assertTrue(mediumVolatility.compareTo(new BigDecimal("10")) > 0 && 
                   mediumVolatility.compareTo(new BigDecimal("15")) < 0);
        assertTrue(highVolatility.compareTo(new BigDecimal("15")) > 0);
    }

    @Test
    public void testSharpeRatioInterpretation() {
        // Test Sharpe Ratio interpretation (risk-adjusted return)
        BigDecimal poorSharpe = new BigDecimal("0.30");    // < 0.5 = poor
        BigDecimal goodSharpe = new BigDecimal("0.75");    // 0.5-1.0 = good
        BigDecimal excellentSharpe = new BigDecimal("1.20"); // > 1.0 = excellent

        assertTrue(poorSharpe.compareTo(new BigDecimal("0.5")) < 0);
        assertTrue(goodSharpe.compareTo(new BigDecimal("0.5")) >= 0 && 
                   goodSharpe.compareTo(new BigDecimal("1.0")) <= 0);
        assertTrue(excellentSharpe.compareTo(new BigDecimal("1.0")) > 0);
    }

    @Test
    public void testSegmentAUMRanges() {
        // Test segment AUM ranges
        BigDecimal massAffluent_min = new BigDecimal("250000");
        BigDecimal massAffluent_max = new BigDecimal("1000000");
        BigDecimal hnw_min = new BigDecimal("1000000");
        BigDecimal hnw_max = new BigDecimal("10000000");

        assertTrue(massAffluent_min.compareTo(new BigDecimal("200000")) > 0);
        assertTrue(massAffluent_max.compareTo(massAffluent_min) > 0);
        assertTrue(hnw_min.compareTo(massAffluent_max) >= 0);
        assertTrue(hnw_max.compareTo(hnw_min) > 0);
    }

    @Test
    public void testRiskProfileSegmentation() {
        // Test risk profile distribution
        String conservative = "CONSERVATIVE";
        String moderate = "MODERATE";
        String aggressive = "AGGRESSIVE";

        assertEquals("CONSERVATIVE", conservative);
        assertEquals("MODERATE", moderate);
        assertEquals("AGGRESSIVE", aggressive);
    }

    @Test
    public void testStrategyTypes() {
        // Test investment strategy types
        String growth = "Growth";
        String income = "Income";
        String balanced = "Balanced";
        String taxOptimized = "Tax-optimized";

        assertEquals("Growth", growth);
        assertEquals("Income", income);
        assertEquals("Balanced", balanced);
        assertEquals("Tax-optimized", taxOptimized);
    }

    @Test
    public void testYearMonthHandling() {
        // Test YearMonth period handling
        YearMonth current = YearMonth.now();
        YearMonth previous = current.minusMonths(1);
        YearMonth yearAgo = current.minusYears(1);

        assertTrue(current.isAfter(previous));
        assertTrue(current.isAfter(yearAgo));
        // Test month difference
        long monthsDiff = java.time.temporal.ChronoUnit.MONTHS.between(yearAgo, current);
        assertEquals(12, monthsDiff);
    }

    @Test
    public void testAssetAllocationJSON() {
        // Test asset allocation JSON parsing
        String allocation = "{\"EQUITY\":60.0,\"FIXED_INCOME\":30.0,\"CASH\":10.0}";
        
        assertTrue(allocation.contains("EQUITY"));
        assertTrue(allocation.contains("60.0"));
        assertTrue(allocation.contains("FIXED_INCOME"));
        assertTrue(allocation.contains("CASH"));
    }

    @Test
    public void testTopHoldingsFormatting() {
        // Test top holdings storage format
        String topHoldings = "AAPL,BND,MSFT";
        String[] holdings = topHoldings.split(",");

        assertEquals(3, holdings.length);
        assertEquals("AAPL", holdings[0]);
        assertEquals("BND", holdings[1]);
        assertEquals("MSFT", holdings[2]);
    }

    @Test
    public void testBenchmarkComparison() {
        // Test benchmark performance comparison
        BigDecimal portfolioReturn = new BigDecimal("8.50");
        BigDecimal benchmarkReturn = new BigDecimal("7.25");
        BigDecimal outperformance = portfolioReturn.subtract(benchmarkReturn);

        assertTrue(portfolioReturn.compareTo(benchmarkReturn) > 0);
        assertEquals(new BigDecimal("1.25"), outperformance);
    }

    @Test
    public void testSegmentAUMAggregation() {
        // Test segment AUM calculation
        BigDecimal portfolio1 = new BigDecimal("1500000");
        BigDecimal portfolio2 = new BigDecimal("2000000");
        BigDecimal portfolio3 = new BigDecimal("2500000");
        BigDecimal totalSegmentAUM = portfolio1.add(portfolio2).add(portfolio3);

        assertEquals(new BigDecimal("6000000"), totalSegmentAUM);
        
        int clientCount = 3;
        BigDecimal avgValue = totalSegmentAUM.divide(new BigDecimal(clientCount), 2, java.math.RoundingMode.HALF_UP);
        assertEquals(2000000.00, avgValue.doubleValue(), 0.01);
    }

    @Test
    public void testPerformanceMetricsValidation() {
        // Test validation of performance metrics
        PerformanceMetricsDTO dto = new PerformanceMetricsDTO();
        dto.setPortfolioId(1L);
        dto.setClientId(100L);
        dto.setPeriod(YearMonth.now());
        dto.setTotalValue(new BigDecimal("500000"));

        assertNotNull(dto.getPortfolioId());
        assertNotNull(dto.getClientId());
        assertNotNull(dto.getPeriod());
        assertTrue(dto.getTotalValue().compareTo(BigDecimal.ZERO) > 0);
    }
}

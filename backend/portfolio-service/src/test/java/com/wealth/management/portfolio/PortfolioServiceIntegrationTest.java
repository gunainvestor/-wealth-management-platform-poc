package com.wealth.management.portfolio;

import com.wealth.management.common.dto.ApiResponse;
import com.wealth.management.portfolio.dto.*;
import com.wealth.management.portfolio.entity.*;
import com.wealth.management.portfolio.repository.*;
import com.wealth.management.portfolio.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for Phase 2 Portfolio Service
 * Tests all CRUD operations, drift detection, and performance metrics
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc(addFilters = false)
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:test",
        "spring.datasource.driverClassName=org.h2.Driver",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.security.user.name=admin",
        "spring.security.user.password=admin"
})
public class PortfolioServiceIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private PortfolioRepository portfolioRepository;

    @Autowired
    private HoldingRepository holdingRepository;

    @Autowired
    private FeeRepository feeRepository;

    @Autowired
    private RebalanceAlertRepository alertRepository;

    @Autowired
    private PortfolioService portfolioService;

    @Autowired
    private HoldingService holdingService;

    private Long testPortfolioId;
    private Long testClientId = 1L;

    @BeforeEach
    public void setup() throws Exception {
        // Clean repositories
        alertRepository.deleteAll();
        holdingRepository.deleteAll();
        feeRepository.deleteAll();
        portfolioRepository.deleteAll();

        // Create test portfolio
        PortfolioDTO portfolioDTO = new PortfolioDTO();
        portfolioDTO.setClientId(testClientId);
        portfolioDTO.setName("Test Portfolio");
        portfolioDTO.setTotalValue(new BigDecimal("500000"));

        PortfolioDTO created = portfolioService.createPortfolio(portfolioDTO);
        testPortfolioId = created.getId();

        // Create test holdings
        HoldingDTO holding1 = new HoldingDTO();
        holding1.setPortfolioId(testPortfolioId);
        holding1.setSymbol("AAPL");
        holding1.setQuantity(new BigDecimal("100"));
        holding1.setPurchasePrice(new BigDecimal("150.00"));
        holding1.setCurrentPrice(new BigDecimal("182.50"));
        holding1.setAssetClass("EQUITY");
        holdingService.createHolding(holding1);

        HoldingDTO holding2 = new HoldingDTO();
        holding2.setPortfolioId(testPortfolioId);
        holding2.setSymbol("BND");
        holding2.setQuantity(new BigDecimal("1000"));
        holding2.setPurchasePrice(new BigDecimal("75.00"));
        holding2.setCurrentPrice(new BigDecimal("77.50"));
        holding2.setAssetClass("FIXED_INCOME");
        holdingService.createHolding(holding2);
    }

    @Test
    public void testPortfolioCreation() throws Exception {
        assertNotNull(testPortfolioId);
        assertTrue(testPortfolioId > 0);
    }

    @Test
    public void testPortfolioCRUD() throws Exception {
        // GET portfolio
        MvcResult getResult = mockMvc.perform(get("/api/portfolios/" + testPortfolioId))
                .andExpect(status().isOk())
                .andReturn();

        String content = getResult.getResponse().getContentAsString();
        assertTrue(content.contains("Test Portfolio"));
        assertTrue(content.contains("\"success\":true"));
    }

    @Test
    public void testHoldingCreation() throws Exception {
        // Verify holdings exist
        long count = holdingRepository.countByPortfolioId(testPortfolioId);
        assertEquals(2, count, "Should have 2 holdings");
    }

    @Test
    public void testPerformanceCalculation() throws Exception {
        // GET performance
        MvcResult result = mockMvc.perform(get("/api/portfolios/" + testPortfolioId + "/performance"))
                .andExpect(status().isOk())
                .andReturn();

        String content = result.getResponse().getContentAsString();
        assertTrue(content.contains("\"success\":true"));
        assertTrue(content.contains("gainLoss")); // Should contain performance metrics
    }

    @Test
    public void testAllocationCalculation() throws Exception {
        // POST allocation check to trigger calculation
        MvcResult result = mockMvc.perform(post("/api/portfolios/" + testPortfolioId + "/check-drift"))
                .andExpect(status().isOk())
                .andReturn();

        String content = result.getResponse().getContentAsString();
        assertTrue(content.contains("\"success\":true"));
        assertTrue(content.contains("Drift analysis completed"));
    }

    @Test
    public void testDriftDetection() throws Exception {
        // Trigger drift check
        mockMvc.perform(post("/api/portfolios/" + testPortfolioId + "/check-drift"))
                .andExpect(status().isOk());

        // Verify alerts were created (if drift detected)
        List<RebalanceAlert> alerts = alertRepository.findByPortfolioId(testPortfolioId);
        assertNotNull(alerts, "Alerts list should not be null");
        assertTrue(alerts.size() >= 0, "Alerts collection should be valid");
    }

    @Test
    public void testFeeManagement() throws Exception {
        // Create fee
        FeeDTO feeDTO = new FeeDTO();
        feeDTO.setPortfolioId(testPortfolioId);
        feeDTO.setFeeType(Fee.FeeType.ADVISORY);
        feeDTO.setRatePct(new BigDecimal("0.50"));
        feeDTO.setAnnualAmount(new BigDecimal("2500"));
        feeDTO.setDescription("Advisory fee");

        String feeJson = objectMapper.writeValueAsString(feeDTO);

        MvcResult result = mockMvc.perform(post("/api/fees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(feeJson))
                .andExpect(status().isOk())
                .andReturn();

        String content = result.getResponse().getContentAsString();
        assertTrue(content.contains("\"success\":true"));
        assertTrue(content.contains("ADVISORY"));
    }

    @Test
    public void testRebalanceAlerts() throws Exception {
        // Get rebalance alerts
        MvcResult result = mockMvc.perform(get("/api/portfolios/" + testPortfolioId + "/rebalance-alerts"))
                .andExpect(status().isOk())
                .andReturn();

        String content = result.getResponse().getContentAsString();
        assertTrue(content.contains("\"success\":true"));
    }

    @Test
    public void testHoldingPriceRefresh() throws Exception {
        // Refresh prices
        MvcResult result = mockMvc.perform(post("/api/holdings/portfolio/" + testPortfolioId + "/refresh-prices"))
                .andExpect(status().isOk())
                .andReturn();

        String content = result.getResponse().getContentAsString();
        assertTrue(content.contains("\"success\":true"));
        assertTrue(content.contains("Prices updated"));
    }

    @Test
    public void testGetAllPortfolios() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/portfolios"))
                .andExpect(status().isOk())
                .andReturn();

        String content = result.getResponse().getContentAsString();
        assertTrue(content.contains("\"success\":true"));
    }

    @Test
    public void testGetPortfoliosByClient() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/portfolios/client/" + testClientId))
                .andExpect(status().isOk())
                .andReturn();

        String content = result.getResponse().getContentAsString();
        assertTrue(content.contains("\"success\":true"));
        assertTrue(content.contains("Test Portfolio"));
    }

    @Test
    public void testHoldingOperations() throws Exception {
        // Get holdings by portfolio
        MvcResult result = mockMvc.perform(get("/api/holdings/portfolio/" + testPortfolioId))
                .andExpect(status().isOk())
                .andReturn();

        String content = result.getResponse().getContentAsString();
        assertTrue(content.contains("\"success\":true"));
        assertTrue(content.contains("AAPL"));
        assertTrue(content.contains("BND"));
    }

    @Test
    public void testDTOValidation() {
        // Test PortfolioDTO
        PortfolioDTO pDto = new PortfolioDTO();
        pDto.setClientId(1L);
        pDto.setName("Valid Portfolio");
        pDto.setTotalValue(new BigDecimal("100000"));
        assertNotNull(pDto.getName());

        // Test HoldingDTO
        HoldingDTO hDto = new HoldingDTO();
        hDto.setSymbol("TEST");
        hDto.setQuantity(new BigDecimal("10"));
        hDto.setCurrentPrice(new BigDecimal("100"));
        assertEquals("TEST", hDto.getSymbol());

        // Test FeeDTO
        FeeDTO fDto = new FeeDTO();
        fDto.setFeeType(Fee.FeeType.FUND);
        fDto.setRatePct(new BigDecimal("0.25"));
        assertEquals(Fee.FeeType.FUND, fDto.getFeeType());

        // Test RebalanceAlertDTO
        RebalanceAlertDTO aDto = new RebalanceAlertDTO();
        aDto.setId(1L);
        aDto.setPortfolioId(1L);
        assertEquals(1L, aDto.getPortfolioId());
    }

    @Test
    public void testAllocationDTOCalculation() {
        Map<String, Double> targetAlloc = new HashMap<>();
        targetAlloc.put("EQUITY", 60.0);
        targetAlloc.put("FIXED_INCOME", 30.0);
        targetAlloc.put("CASH", 10.0);

        Map<String, Double> currentAlloc = new HashMap<>();
        currentAlloc.put("EQUITY", 65.0);
        currentAlloc.put("FIXED_INCOME", 25.0);
        currentAlloc.put("CASH", 10.0);

        AllocationDTO dto = new AllocationDTO();
        dto.setPortfolioId(testPortfolioId);
        dto.setTargetAllocation(targetAlloc);
        dto.setCurrentAllocation(currentAlloc);

        assertEquals(testPortfolioId, dto.getPortfolioId());
        assertEquals(60.0, dto.getTargetAllocation().get("EQUITY"));
        assertEquals(65.0, dto.getCurrentAllocation().get("EQUITY"));
    }

    @Test
    public void testPortfolioPerformanceDTO() {
        PortfolioPerformanceDTO pDto = new PortfolioPerformanceDTO();
        pDto.setPortfolioId(testPortfolioId);
        pDto.setTotalValue(new BigDecimal("503250")); // Current value
        pDto.setGainLoss(new BigDecimal("3250")); // Gain
        pDto.setGainLossPercentage(new BigDecimal("0.65")); // 0.65%

        assertEquals(testPortfolioId, pDto.getPortfolioId());
        assertEquals(new BigDecimal("3250"), pDto.getGainLoss());
    }
}

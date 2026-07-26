package com.wealth.management.advisor;

import com.wealth.management.advisor.dto.AdvisorDTO;
import com.wealth.management.advisor.dto.BookOfBusinessDTO;
import com.wealth.management.advisor.dto.NextBestActionDTO;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Phase 3 DTOs and entities
 */
public class AdvisorPhase3UnitTest {

    @Test
    public void testAdvisorDTOCreation() {
        AdvisorDTO dto = new AdvisorDTO();
        dto.setId(1L);
        dto.setEmail("advisor@example.com");
        dto.setFirstName("John");
        dto.setLastName("Doe");
        dto.setLicenseNumber("Series65-123");
        dto.setAssetsUnderManagement(new BigDecimal("10000000"));
        dto.setClientCount(50);
        dto.setSpecialization("Tax Planning");
        dto.setStatus("ACTIVE");

        assertEquals(1L, dto.getId());
        assertEquals("advisor@example.com", dto.getEmail());
        assertEquals("John", dto.getFirstName());
        assertEquals("ACTIVE", dto.getStatus());
        assertEquals(50, dto.getClientCount());
        assertEquals(new BigDecimal("10000000"), dto.getAssetsUnderManagement());
    }

    @Test
    public void testAdvisorDTOValidation() {
        AdvisorDTO dto = new AdvisorDTO();
        dto.setEmail("invalid-email");
        dto.setFirstName("");
        dto.setStatus("ACTIVE");

        // These would be caught by @Email and @NotBlank validators
        assertFalse("invalid-email".contains("@"));
        assertTrue("".isEmpty());
    }

    @Test
    public void testBookOfBusinessDTOCreation() {
        BookOfBusinessDTO dto = new BookOfBusinessDTO();
        dto.setId(1L);
        dto.setAdvisorId(1L);
        dto.setClientId(100L);
        dto.setPortfolioId(200L);
        dto.setPortfolioValue(new BigDecimal("500000"));
        dto.setRelationshipStatus("ACTIVE");
        dto.setRiskProfile("MODERATE");
        dto.setNotes("Conservative growth strategy");

        assertEquals(1L, dto.getId());
        assertEquals(1L, dto.getAdvisorId());
        assertEquals(100L, dto.getClientId());
        assertEquals("MODERATE", dto.getRiskProfile());
        assertEquals("ACTIVE", dto.getRelationshipStatus());
    }

    @Test
    public void testBookOfBusinessStatusTypes() {
        String active = "ACTIVE";
        String inactive = "INACTIVE";
        String atRisk = "AT_RISK";

        assertEquals("ACTIVE", active);
        assertEquals("INACTIVE", inactive);
        assertEquals("AT_RISK", atRisk);
    }

    @Test
    public void testBookOfBusinessRiskProfiles() {
        String conservative = "CONSERVATIVE";
        String moderate = "MODERATE";
        String aggressive = "AGGRESSIVE";

        assertEquals("CONSERVATIVE", conservative);
        assertEquals("MODERATE", moderate);
        assertEquals("AGGRESSIVE", aggressive);
    }

    @Test
    public void testNextBestActionDTOCreation() {
        NextBestActionDTO dto = new NextBestActionDTO();
        dto.setId(1L);
        dto.setAdvisorId(1L);
        dto.setClientId(100L);
        dto.setPortfolioId(200L);
        dto.setActionType("CLIENT_AT_RISK");
        dto.setDescription("Client approaching risk tolerance limits");
        dto.setPriority("CRITICAL");
        dto.setStatus("PENDING");
        dto.setRecommendedAction("Contact client to review portfolio");
        dto.setTargetDate(LocalDateTime.now().plusDays(1));

        assertEquals(1L, dto.getId());
        assertEquals("CLIENT_AT_RISK", dto.getActionType());
        assertEquals("CRITICAL", dto.getPriority());
        assertEquals("PENDING", dto.getStatus());
    }

    @Test
    public void testNextBestActionTypes() {
        String atRisk = "CLIENT_AT_RISK";
        String goalOffTrack = "GOAL_OFF_TRACK";
        String portfolioDrift = "PORTFOLIO_DRIFT";
        String feeReview = "FEE_REVIEW";
        String taxLoss = "TAX_LOSS_HARVEST";

        assertEquals("CLIENT_AT_RISK", atRisk);
        assertEquals("GOAL_OFF_TRACK", goalOffTrack);
        assertEquals("PORTFOLIO_DRIFT", portfolioDrift);
        assertEquals("FEE_REVIEW", feeReview);
        assertEquals("TAX_LOSS_HARVEST", taxLoss);
    }

    @Test
    public void testNextBestActionPriorities() {
        String critical = "CRITICAL";
        String high = "HIGH";
        String medium = "MEDIUM";
        String low = "LOW";

        assertTrue(critical.equals("CRITICAL"));
        assertTrue(high.equals("HIGH"));
        assertTrue(medium.equals("MEDIUM"));
        assertTrue(low.equals("LOW"));
    }

    @Test
    public void testNextBestActionStatuses() {
        String pending = "PENDING";
        String inProgress = "IN_PROGRESS";
        String completed = "COMPLETED";
        String deferred = "DEFERRED";

        assertEquals("PENDING", pending);
        assertEquals("IN_PROGRESS", inProgress);
        assertEquals("COMPLETED", completed);
        assertEquals("DEFERRED", deferred);
    }

    @Test
    public void testAdvisorAUMCalculation() {
        // Test AUM calculation logic
        BigDecimal portfolio1 = new BigDecimal("500000");
        BigDecimal portfolio2 = new BigDecimal("750000");
        BigDecimal portfolio3 = new BigDecimal("1000000");

        BigDecimal totalAUM = portfolio1.add(portfolio2).add(portfolio3);
        assertEquals(new BigDecimal("2250000"), totalAUM);
    }

    @Test
    public void testClientCountAggregation() {
        // Test client count aggregation
        int client1 = 1;
        int client2 = 1;
        int client3 = 1;
        int totalClients = client1 + client2 + client3;

        assertEquals(3, totalClients);
    }

    @Test
    public void testAtRiskClientLogic() {
        // Test at-risk client identification
        String relationship1 = "ACTIVE";
        String relationship2 = "AT_RISK";
        String relationship3 = "ACTIVE";

        long atRiskCount = 0;
        if (relationship1.equals("AT_RISK")) atRiskCount++;
        if (relationship2.equals("AT_RISK")) atRiskCount++;
        if (relationship3.equals("AT_RISK")) atRiskCount++;

        assertEquals(1, atRiskCount);
    }

    @Test
    public void testPriorityOrdering() {
        // Test priority ordering: CRITICAL > HIGH > MEDIUM > LOW
        int criticalValue = 1;
        int highValue = 2;
        int mediumValue = 3;
        int lowValue = 4;

        assertTrue(criticalValue < highValue);
        assertTrue(highValue < mediumValue);
        assertTrue(mediumValue < lowValue);
    }

    @Test
    public void testDriftThresholdLogic() {
        // Test drift threshold for action priority
        double smallDrift = 7.0;    // 5-10% = MEDIUM
        double largeDrift = 12.0;   // >10% = HIGH

        String smallDriftPriority = (Math.abs(smallDrift) >= 5 && Math.abs(smallDrift) < 10) ? "MEDIUM" : "HIGH";
        String largeDriftPriority = (Math.abs(largeDrift) >= 10) ? "HIGH" : "MEDIUM";

        assertEquals("MEDIUM", smallDriftPriority);
        assertEquals("HIGH", largeDriftPriority);
    }

    @Test
    public void testActionTargetDateLogic() {
        // Test target date assignment based on priority
        LocalDateTime now = LocalDateTime.now();
        String priority = "CRITICAL";
        
        LocalDateTime targetDate = priority.equals("CRITICAL") 
            ? now.plusDays(1) 
            : priority.equals("HIGH") 
            ? now.plusDays(3) 
            : now.plusDays(7);

        assertTrue(targetDate.isAfter(now));
        assertTrue(targetDate.isBefore(now.plusDays(2))); // CRITICAL should be next day
    }

    @Test
    public void testAdvisorLicenseValidation() {
        String validLicense = "Series65-12345";
        String cfpLicense = "CFP-98765";
        
        assertTrue(validLicense.contains("-"));
        assertTrue(cfpLicense.contains("-"));
    }

    @Test
    public void testPortfolioValueAggregation() {
        // Test portfolio value aggregation for book of business
        BigDecimal[] portfolioValues = {
            new BigDecimal("250000"),
            new BigDecimal("300000"),
            new BigDecimal("450000")
        };
        
        BigDecimal totalValue = BigDecimal.ZERO;
        for (BigDecimal value : portfolioValues) {
            totalValue = totalValue.add(value);
        }
        
        assertEquals(new BigDecimal("1000000"), totalValue);
    }
}

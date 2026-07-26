package com.wealth.management.portfolio.config;

import com.wealth.management.portfolio.dto.*;
import com.wealth.management.portfolio.entity.Fee;
import com.wealth.management.portfolio.service.FeeService;
import com.wealth.management.portfolio.service.HoldingService;
import com.wealth.management.portfolio.service.PortfolioService;
import com.wealth.management.portfolio.service.RebalanceAlertService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;

@Configuration
public class DataInitializer {
    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    @Bean
    public CommandLineRunner initPortfolioData(PortfolioService portfolioService,
                                               HoldingService holdingService,
                                               FeeService feeService,
                                               RebalanceAlertService rebalanceAlertService) {
        return args -> {
            logger.info("Initializing Portfolio Service sample data...");

            try {
                // Create sample portfolio
                PortfolioDTO portfolio = new PortfolioDTO();
                portfolio.setClientId(1L);
                portfolio.setName("Balanced Growth Portfolio");
                portfolio.setTotalValue(new BigDecimal("500000"));
                portfolio.setTargetAllocation("{\"EQUITY\": 60, \"FIXED_INCOME\": 30, \"CASH\": 10}");

                PortfolioDTO savedPortfolio = portfolioService.createPortfolio(portfolio);
                logger.info("Created portfolio: {}", savedPortfolio.getName());

                // Add sample holdings
                HoldingDTO holding1 = new HoldingDTO();
                holding1.setPortfolioId(savedPortfolio.getId());
                holding1.setSymbol("AAPL");
                holding1.setQuantity(new BigDecimal("100"));
                holding1.setPurchasePrice(new BigDecimal("150.00"));
                holding1.setCurrentPrice(new BigDecimal("182.50"));
                holding1.setAssetClass("EQUITY");
                holdingService.createHolding(holding1);

                HoldingDTO holding2 = new HoldingDTO();
                holding2.setPortfolioId(savedPortfolio.getId());
                holding2.setSymbol("BND");
                holding2.setQuantity(new BigDecimal("1000"));
                holding2.setPurchasePrice(new BigDecimal("75.00"));
                holding2.setCurrentPrice(new BigDecimal("77.50"));
                holding2.setAssetClass("FIXED_INCOME");
                holdingService.createHolding(holding2);

                // Add sample fees
                FeeDTO fee = new FeeDTO();
                fee.setPortfolioId(savedPortfolio.getId());
                fee.setFeeType(Fee.FeeType.ADVISORY);
                fee.setRatePct(new BigDecimal("0.50"));
                fee.setAnnualAmount(new BigDecimal("2500"));
                feeService.createFee(fee);

                // Check for drift
                rebalanceAlertService.checkAndCreateAlerts(savedPortfolio.getId());

                logger.info("Portfolio Service initialization complete");

            } catch (Exception e) {
                logger.warn("Error initializing sample data: {}", e.getMessage());
            }
        };
    }
}

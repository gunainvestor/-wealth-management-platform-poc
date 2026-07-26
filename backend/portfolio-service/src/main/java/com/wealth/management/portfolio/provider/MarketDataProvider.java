package com.wealth.management.portfolio.provider;

import java.math.BigDecimal;
import java.util.Map;

public interface MarketDataProvider {
    /**
     * Get current price for a single symbol
     */
    BigDecimal getCurrentPrice(String symbol);

    /**
     * Get current prices for multiple symbols
     */
    Map<String, BigDecimal> getPrices(String... symbols);

    /**
     * Check if provider is available/connected
     */
    boolean isAvailable();
}

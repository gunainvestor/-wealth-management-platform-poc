package com.wealth.management.portfolio.provider;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@Component
public class MockMarketDataProvider implements MarketDataProvider {
    private static final Map<String, BigDecimal> MOCK_PRICES = new HashMap<>();
    private static final Random RANDOM = new Random(42); // Seeded for consistency

    static {
        // Initialize with realistic mock prices
        MOCK_PRICES.put("AAPL", new BigDecimal("182.50"));
        MOCK_PRICES.put("MSFT", new BigDecimal("415.30"));
        MOCK_PRICES.put("GOOGL", new BigDecimal("140.80"));
        MOCK_PRICES.put("AMZN", new BigDecimal("178.90"));
        MOCK_PRICES.put("TSLA", new BigDecimal("242.10"));
        MOCK_PRICES.put("META", new BigDecimal("485.20"));
        MOCK_PRICES.put("NVDA", new BigDecimal("875.50"));
        MOCK_PRICES.put("BRK.B", new BigDecimal("385.60"));
        MOCK_PRICES.put("V", new BigDecimal("268.40"));
        MOCK_PRICES.put("JNJ", new BigDecimal("158.20"));
        MOCK_PRICES.put("VOO", new BigDecimal("525.80")); // S&P 500 ETF
        MOCK_PRICES.put("BND", new BigDecimal("77.50"));   // Bond ETF
        MOCK_PRICES.put("GLD", new BigDecimal("198.30"));  // Gold ETF
    }

    @Override
    @Cacheable(value = "mock_stock_price", key = "#symbol", unless = "#result == null")
    public BigDecimal getCurrentPrice(String symbol) {
        // Return stored price with small random variation (+/- 0.5%)
        BigDecimal basePrice = MOCK_PRICES.getOrDefault(symbol, new BigDecimal("100.00"));
        double variation = (RANDOM.nextDouble() - 0.5) * 0.01; // ±0.5%
        return basePrice.add(basePrice.multiply(BigDecimal.valueOf(variation)));
    }

    @Override
    public Map<String, BigDecimal> getPrices(String... symbols) {
        Map<String, BigDecimal> prices = new HashMap<>();
        for (String symbol : symbols) {
            prices.put(symbol, getCurrentPrice(symbol));
        }
        return prices;
    }

    @Override
    public boolean isAvailable() {
        return true; // Mock provider always available
    }
}

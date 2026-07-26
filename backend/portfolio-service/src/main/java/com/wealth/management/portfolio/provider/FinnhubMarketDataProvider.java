package com.wealth.management.portfolio.provider;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Component
@ConditionalOnProperty(name = "finnhub.api.enabled", havingValue = "true", matchIfMissing = false)
public class FinnhubMarketDataProvider implements MarketDataProvider {
    private static final Logger logger = LoggerFactory.getLogger(FinnhubMarketDataProvider.class);

    @Value("${finnhub.api.key:}")
    private String apiKey;

    @Value("${finnhub.api.url:https://finnhub.io/api/v1}")
    private String apiUrl;

    private final RestTemplate restTemplate;
    private final MarketDataProvider fallbackProvider;

    public FinnhubMarketDataProvider(RestTemplate restTemplate, MockMarketDataProvider mockProvider) {
        this.restTemplate = restTemplate;
        this.fallbackProvider = mockProvider;
    }

    @Override
    @Cacheable(value = "stock_price", key = "#symbol", unless = "#result == null")
    public BigDecimal getCurrentPrice(String symbol) {
        try {
            if (!isAvailable()) {
                return fallbackProvider.getCurrentPrice(symbol);
            }

            // Finnhub quote endpoint: /quote?symbol=AAPL&token=TOKEN
            String url = apiUrl + "/quote?symbol=" + symbol + "&token=" + apiKey;
            Map<String, Object> response = restTemplate.getForObject(url, Map.class);

            if (response != null && response.containsKey("c")) {
                Double price = (Double) response.get("c");
                return BigDecimal.valueOf(price);
            }

            logger.warn("No price data from Finnhub for {}", symbol);
            return fallbackProvider.getCurrentPrice(symbol);

        } catch (Exception e) {
            logger.warn("Finnhub API error for {}: {}, falling back to mock data", symbol, e.getMessage());
            return fallbackProvider.getCurrentPrice(symbol);
        }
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
        return apiKey != null && !apiKey.isEmpty();
    }
}

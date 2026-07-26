package com.wealth.management.portfolio;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.ComponentScan;

/**
 * Portfolio Service main application entry point.
 * Manages investment portfolios, holdings, and performance metrics.
 */
@SpringBootApplication
@EnableCaching
@ComponentScan(basePackages = {
        "com.wealth.management.portfolio",
        "com.wealth.management.common"
})
public class PortfolioServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(PortfolioServiceApplication.class, args);
    }
}
}

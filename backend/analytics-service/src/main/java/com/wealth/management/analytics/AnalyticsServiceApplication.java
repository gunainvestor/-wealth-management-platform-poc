package com.wealth.management.analytics;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;

/**
 * Analytics Service main application entry point.
 * Aggregates data from other microservices for reporting and dashboards.
 */
@SpringBootApplication
@EnableCaching
@EnableFeignClients
@ComponentScan(basePackages = {
        "com.wealth.management.analytics",
        "com.wealth.management.common"
})
public class AnalyticsServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AnalyticsServiceApplication.class, args);
    }
}

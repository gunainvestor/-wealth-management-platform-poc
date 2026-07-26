package com.wealth.management.advisor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.ComponentScan;

/**
 * Advisor Service main application entry point.
 * Manages financial advisors and their client relationships.
 */
@SpringBootApplication
@EnableCaching
@ComponentScan(basePackages = {
        "com.wealth.management.advisor",
        "com.wealth.management.common"
})
public class AdvisorServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AdvisorServiceApplication.class, args);
    }
}

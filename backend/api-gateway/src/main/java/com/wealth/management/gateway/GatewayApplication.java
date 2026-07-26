package com.wealth.management.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.ComponentScan;

/**
 * API Gateway main application entry point.
 * Routes requests to appropriate microservices and handles cross-cutting concerns.
 */
@SpringBootApplication
@EnableCaching
@ComponentScan(basePackages = {
        "com.wealth.management.gateway",
        "com.wealth.management.common"
})
public class GatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }
}

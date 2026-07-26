package com.wealth.management.monolith;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;

/**
 * Backend Monolith main application entry point.
 * Single deployable JAR combining all microservices for free-tier cloud deployment.
 * In production, each service would be deployed separately.
 * This allows cost-effective deployment on platforms like Render.
 */
@SpringBootApplication
@EnableFeignClients
@ComponentScan(basePackages = {
        "com.wealth.management.client",
        "com.wealth.management.portfolio",
        "com.wealth.management.advisor",
        "com.wealth.management.analytics",
        "com.wealth.management.gateway",
        "com.wealth.management.common"
})
public class MonolithApplication {

    public static void main(String[] args) {
        SpringApplication.run(MonolithApplication.class, args);
    }
}

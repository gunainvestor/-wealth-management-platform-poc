package com.wealth.management.gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Gateway route configuration
 */
@Configuration
public class GatewayRouteConfig {

    @Bean
    public RouteLocator routeLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                // Client Service Routes
                .route("client-service", r -> r
                        .path("/api/clients/**", "/api/goals/**", "/api/households/**")
                        .uri("http://localhost:8081"))

                // Portfolio Service Routes
                .route("portfolio-service", r -> r
                        .path("/api/portfolios/**", "/api/holdings/**", "/api/fees/**")
                        .uri("http://localhost:8082"))

                // Advisor Service Routes
                .route("advisor-service", r -> r
                        .path("/api/advisors/**", "/api/book-of-business/**", "/api/next-best-actions/**")
                        .uri("http://localhost:8083"))

                // Analytics Service Routes
                .route("analytics-service", r -> r
                        .path("/api/analytics/**")
                        .uri("http://localhost:8084"))

                .build();
    }
}

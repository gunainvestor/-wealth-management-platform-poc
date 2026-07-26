package com.wealth.management.gateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * Logging filter for request/response tracking
 */
@Component
@Slf4j
public class LoggingFilter extends AbstractGatewayFilterFactory<LoggingFilter.Config> {

    public LoggingFilter() {
        super(Config.class);
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            ServerHttpRequest request = exchange.getRequest();
            String traceId = UUID.randomUUID().toString();
            
            long startTime = System.currentTimeMillis();
            
            log.info("[{}] {} {} started", traceId, request.getMethod(), request.getPath().value());

            return chain.filter(exchange)
                    .doOnSuccess(v -> {
                        ServerHttpResponse response = exchange.getResponse();
                        long duration = System.currentTimeMillis() - startTime;
                        log.info("[{}] {} {} completed with status {} in {}ms", 
                                traceId, request.getMethod(), request.getPath().value(), 
                                response.getStatusCode(), duration);
                    })
                    .doOnError(error -> {
                        long duration = System.currentTimeMillis() - startTime;
                        log.error("[{}] {} {} failed with error in {}ms: {}", 
                                traceId, request.getMethod(), request.getPath().value(), 
                                duration, error.getMessage());
                    });
        };
    }

    public static class Config {
        // Configuration placeholder
    }
}

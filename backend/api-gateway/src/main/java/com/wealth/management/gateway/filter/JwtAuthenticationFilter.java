package com.wealth.management.gateway.filter;

import com.wealth.management.common.security.JwtProvider;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * JWT Authentication filter for API Gateway
 */
@Component
@Slf4j
public class JwtAuthenticationFilter extends AbstractGatewayFilterFactory<JwtAuthenticationFilter.Config> {
    private final JwtProvider jwtProvider;

    public JwtAuthenticationFilter(JwtProvider jwtProvider) {
        super(Config.class);
        this.jwtProvider = jwtProvider;
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            ServerHttpRequest request = exchange.getRequest();
            
            // Skip authentication for public routes
            if (isPublicRoute(request.getPath().value())) {
                return chain.filter(exchange);
            }

            try {
                // Extract JWT token from Authorization header
                String authHeader = request.getHeaders().getFirst("Authorization");
                if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                    log.warn("Missing or invalid Authorization header for {}", request.getPath());
                    return onError(exchange, "Unauthorized: Missing or invalid token", HttpStatus.UNAUTHORIZED);
                }

                String token = authHeader.substring(7);
                
                // Validate token
                if (!jwtProvider.validateToken(token)) {
                    log.warn("Invalid token for {}", request.getPath());
                    return onError(exchange, "Unauthorized: Invalid token", HttpStatus.UNAUTHORIZED);
                }

                // Extract subject (userId) from token
                String userId = jwtProvider.getSubjectFromToken(token);
                
                // Add userId to request headers for downstream services
                ServerHttpRequest modifiedRequest = request.mutate()
                        .header("X-User-ID", userId)
                        .build();
                
                log.debug("JWT validated for user: {} accessing {}", userId, request.getPath());
                return chain.filter(exchange.mutate().request(modifiedRequest).build());

            } catch (Exception e) {
                log.error("JWT validation error: {}", e.getMessage());
                return onError(exchange, "Unauthorized: " + e.getMessage(), HttpStatus.UNAUTHORIZED);
            }
        };
    }

    private boolean isPublicRoute(String path) {
        // Public routes that don't require authentication
        return path.contains("/health") || 
               path.contains("/metrics") || 
               path.contains("/info") ||
               path.contains("/auth/login") ||
               path.contains("/auth/register");
    }

    private Mono<Void> onError(ServerWebExchange exchange, String message, HttpStatus status) {
        exchange.getResponse().setStatusCode(status);
        exchange.getResponse().getHeaders().add("Content-Type", "application/json");
        String errorBody = String.format("{\"error\":\"%s\"}", message);
        return exchange.getResponse().writeWith(
                Mono.just(exchange.getResponse().bufferFactory().wrap(errorBody.getBytes()))
        );
    }

    public static class Config {
        // Configuration placeholder
    }
}

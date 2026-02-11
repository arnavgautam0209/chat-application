package com.chat.gateway.config;

import com.chat.gateway.filter.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class GatewayConfig {
    
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("auth-service", r -> r
                        .path("/api/auth/**")
                        .uri("http://localhost:8081"))
                .route("user-service", r -> r
                        .path("/api/users/**")
                        .filters(f -> f.filter(jwtAuthenticationFilter))
                        .uri("http://localhost:8082"))
                // Chat Service Routes (Protected - JWT validation)
                .route("chat-service", r -> r
                        .path("/api/chats/**")
                        .filters(f -> f.filter(jwtAuthenticationFilter))
                        .uri("http://localhost:8083"))
                // WebSocket Route (for chat)
                .route("chat-websocket", r -> r
                        .path("/ws/**")
                        .uri("http://localhost:8083"))
                .route("gateway-health", r -> r
                        .path("/health")
                        .filters(f -> f.setStatus(200))
                        .uri("no://op"))
                .build();
    }
}

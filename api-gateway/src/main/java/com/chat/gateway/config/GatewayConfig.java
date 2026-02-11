package com.chat.gateway.config;

import com.chat.gateway.filter.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class GatewayConfig {
    
    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    
    @Value("${service.auth.url:http://localhost:8081}")
    private String authServiceUrl;
    
    @Value("${service.user.url:http://localhost:8082}")
    private String userServiceUrl;
    
    @Value("${service.chat.url:http://localhost:8083}")
    private String chatServiceUrl;

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("auth-service", r -> r
                        .path("/api/auth/**")
                        .uri(authServiceUrl))
                .route("user-service", r -> r
                        .path("/api/users/**")
                        .filters(f -> f.filter(jwtAuthenticationFilter))
                        .uri(userServiceUrl))
                // Chat Service Routes (Protected - JWT validation)
                .route("chat-service", r -> r
                        .path("/api/chats/**")
                        .filters(f -> f.filter(jwtAuthenticationFilter))
                        .uri(chatServiceUrl))
                // WebSocket Route (for chat)
                .route("chat-websocket", r -> r
                        .path("/ws/**")
                        .uri(chatServiceUrl))
                .route("gateway-health", r -> r
                        .path("/health")
                        .filters(f -> f.setStatus(200))
                        .uri("no://op"))
                .build();
    }
}


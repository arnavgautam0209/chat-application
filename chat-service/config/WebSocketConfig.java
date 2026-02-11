package com.chat.chatservice.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * WebSocket Configuration with STOMP
 * 
 * Interview Talking Points:
 * - STOMP = Simple Text Oriented Messaging Protocol
 * - Built on top of WebSocket (adds pub/sub semantics)
 * - Client subscribes to /topic/chat/{chatId}
 * - Client sends to /app/chat.send
 * - Server broadcasts to all subscribers
 * 
 * Why STOMP?
 * - Simple pub/sub model (like Kafka for frontend)
 * - Built-in Spring Boot support
 * - Automatic message routing
 * - Easy to scale with external message broker (RabbitMQ/Redis)
 */
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {
    
    /**
     * Configure message broker
     * 
     * Interview Note: 
     * - In-memory broker for now (simple broker)
     * - In production, use RabbitMQ or Redis for horizontal scaling
     */
    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        // Enable simple broker for /topic and /queue destinations
        config.enableSimpleBroker("/topic", "/queue");
        
        // Prefix for messages FROM client TO server
        config.setApplicationDestinationPrefixes("/app");
        
        // Prefix for user-specific messages
        config.setUserDestinationPrefix("/user");
    }
    
    /**
     * Register STOMP endpoints
     * 
     * Interview Note: SockJS fallback for browsers without WebSocket support
     */
    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws")
                .setAllowedOriginPatterns("*") // In production, specify frontend domains
                .withSockJS(); // Fallback for older browsers
    }
}
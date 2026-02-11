package com.chat.chatservice.controller;

// import com.chat.chatservice.kafka.KafkaProducer;
import com.chat.chatservice.service.ChatService;
import com.chat.common.dto.MessageDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.util.UUID;

/**
 * WebSocket Controller - Real-time messaging
 * 
 * Interview Talking Points:
 * - @MessageMapping = endpoint client sends to
 * - SimpMessagingTemplate = programmatic message sending
 * - Messages saved to MongoDB before broadcasting
 * - Kafka events published for notifications
 * 
 * Message Flow:
 * 1. Client sends message to /app/chat.send
 * 2. Server saves to MongoDB
 * 3. Server broadcasts to /topic/chat/{chatId}
 * 4. Server publishes Kafka event
 * 5. All subscribers receive message instantly
 */
@Controller
@RequiredArgsConstructor
@Slf4j
public class WebSocketController {
    
    private final ChatService chatService;
    // private final KafkaProducer kafkaProducer;
    private final SimpMessagingTemplate messagingTemplate;
    
    /**
     * Handle incoming chat messages
     * 
     * Client sends to: /app/chat.send
     * Server broadcasts to: /topic/chat/{chatId}
     * 
     * Note: userId should come from JWT token in production
     * For now, we'll accept it in the request payload
     */
    @MessageMapping("/chat.send")
    public void sendMessage(@Payload SendMessageWithUser request) {
        
        log.info("Received message from user {} to chat {}", request.userId(), request.chatId());
        
        // Save message to database
        MessageDTO message = chatService.saveMessage(
            UUID.fromString(request.chatId()),
            UUID.fromString(request.userId()),
            request.content(),
            MessageDTO.MessageType.valueOf(request.type()),
            request.mediaUrl()
        );
        
        // Broadcast to all chat subscribers
        messagingTemplate.convertAndSend(
            "/topic/chat/" + request.chatId(),
            message
        );
        
        // Publish Kafka event (for notifications)
        // kafkaProducer.publishMessageSent(message);
        
        log.info("Message broadcasted successfully: {}", message.getId());
    }
    
    /**
     * Handle message read receipts
     * 
     * Client sends to: /app/chat.read
     */
    @MessageMapping("/chat.read")
    public void markMessageAsRead(@Payload MessageReadRequest request) {
        
        log.info("User {} read message {}", request.userId(), request.messageId());
        
        // Update message status
        chatService.updateMessageStatus(request.messageId(), MessageDTO.MessageStatus.READ);
        
        // Notify sender (optional - for double blue checkmarks)
        messagingTemplate.convertAndSend(
            "/topic/chat/" + request.chatId() + "/read",
            new MessageReadNotification(request.messageId(), request.userId())
        );
        
        // Publish Kafka event
        // kafkaProducer.publishMessageRead(request.messageId(), request.userId());
    }
    
    /**
     * Handle typing indicator
     * 
     * Client sends to: /app/chat.typing
     */
    @MessageMapping("/chat.typing")
    public void handleTyping(@Payload TypingRequest request) {
        
        // Broadcast typing indicator to chat
        messagingTemplate.convertAndSend(
            "/topic/chat/" + request.chatId() + "/typing",
            new TypingNotification(request.userId(), request.typing())
        );
    }
    
    // Request/Response DTOs
    public record SendMessageWithUser(String chatId, String userId, String content, String type, String mediaUrl) {}
    public record MessageReadRequest(String chatId, String messageId, String userId) {}
    public record MessageReadNotification(String messageId, String userId) {}
    public record TypingRequest(String chatId, String userId, boolean typing) {}
    public record TypingNotification(String userId, boolean typing) {}
}
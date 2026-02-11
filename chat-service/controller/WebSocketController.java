package com.chat.chatservice.controller;

import com.chat.chatservice.kafka.KafkaProducer;
import com.chat.chatservice.service.ChatService;
import com.chat.common.dto.MessageDTO;
import com.chat.common.dto.SendMessageRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.util.List;
import java.util.UUID;

/**
 * WebSocket Controller - Real-time messaging
 * 
 * Interview Talking Points:
 * - @MessageMapping = endpoint client sends to
 * - @SendTo = destination server broadcasts to
 * - SimpMessagingTemplate = programmatic message sending
 * 
 * Message Flow:
 * 1. Client sends message to /app/chat.send
 * 2. Server saves to MongoDB
 * 3. Server broadcasts to /topic/chat/{chatId}
 * 4. Server publishes Kafka event (for notifications)
 * 5. All subscribers receive message instantly
 */
@Controller
@RequiredArgsConstructor
@Slf4j
public class WebSocketController {
    
    private final ChatService chatService;
    private final KafkaProducer kafkaProducer;
    private final SimpMessagingTemplate messagingTemplate;
    
    /**
     * Handle incoming chat messages
     * 
     * Client sends to: /app/chat.send
     * Server broadcasts to: /topic/chat/{chatId}
     */
    @MessageMapping("/chat.send")
    public void sendMessage(@Payload SendMessageRequest request, 
                           SimpMessageHeaderAccessor headerAccessor) {
        
        // Extract userId from WebSocket session
        // In production, validate JWT token here
        String userId = headerAccessor.getSessionAttributes().get("userId").toString();
        
        log.info("Received message from user {} to chat {}", userId, request.getChatId());
        
        // Save message to database
        MessageDTO message = chatService.saveMessage(
            UUID.fromString(request.getChatId()),
            UUID.fromString(userId),
            request.getContent(),
            request.getType(),
            request.getMediaUrl()
        );
        
        // Broadcast to all chat subscribers
        messagingTemplate.convertAndSend(
            "/topic/chat/" + request.getChatId(),
            message
        );
        
        // Publish Kafka event (for notifications)
        kafkaProducer.publishMessageSent(message);
        
        log.info("Message broadcasted successfully: {}", message.getId());
    }
    
    /**
     * Handle message read receipts
     * 
     * Client sends to: /app/chat.read
     */
    @MessageMapping("/chat.read")
    public void markMessageAsRead(@Payload MessageReadRequest request,
                                  SimpMessageHeaderAccessor headerAccessor) {
        
        String userId = headerAccessor.getSessionAttributes().get("userId").toString();
        
        log.info("User {} read message {}", userId, request.getMessageId());
        
        // Update message status
        chatService.updateMessageStatus(request.getMessageId(), MessageDTO.MessageStatus.READ);
        
        // Notify sender (optional - for double blue checkmarks)
        messagingTemplate.convertAndSend(
            "/topic/chat/" + request.getChatId() + "/read",
            new MessageReadNotification(request.getMessageId(), userId)
        );
        
        // Publish Kafka event
        kafkaProducer.publishMessageRead(request.getMessageId(), userId);
    }
    
    /**
     * Handle typing indicator
     * 
     * Client sends to: /app/chat.typing
     */
    @MessageMapping("/chat.typing")
    public void handleTyping(@Payload TypingRequest request,
                            SimpMessageHeaderAccessor headerAccessor) {
        
        String userId = headerAccessor.getSessionAttributes().get("userId").toString();
        
        // Broadcast typing indicator to chat
        messagingTemplate.convertAndSend(
            "/topic/chat/" + request.getChatId() + "/typing",
            new TypingNotification(userId, request.isTyping())
        );
    }
    
    // Request/Response DTOs
    public record MessageReadRequest(String chatId, String messageId) {}
    public record MessageReadNotification(String messageId, String userId) {}
    public record TypingRequest(String chatId, boolean typing) {}
    public record TypingNotification(String userId, boolean typing) {}
}
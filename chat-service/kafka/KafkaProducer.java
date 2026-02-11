package com.chat.chatservice.kafka;

import com.chat.common.dto.MessageDTO;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

/**
 * Kafka Producer for Chat Events
 * 
 * Interview Talking Points:
 * - Decouples chat service from other services
 * - Notification service listens to message.sent events
 * - Presence service listens to user.online/offline events
 * - Async/non-blocking - chat doesn't wait for notifications
 * 
 * Why Kafka?
 * - Event-driven architecture (loose coupling)
 * - Multiple consumers can listen to same event
 * - Replay capability for debugging
 * - Horizontal scaling with partitions
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class KafkaProducer {
    
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    
    private static final String MESSAGE_SENT_TOPIC = "message.sent";
    private static final String MESSAGE_READ_TOPIC = "message.read";
    private static final String USER_ONLINE_TOPIC = "user.online";
    private static final String USER_OFFLINE_TOPIC = "user.offline";
    
    /**
     * Publish message sent event
     * 
     * Interview Note: Notification service consumes this
     */
    public void publishMessageSent(MessageDTO message) {
        try {
            String payload = objectMapper.writeValueAsString(message);
            kafkaTemplate.send(MESSAGE_SENT_TOPIC, message.getChatId(), payload);
            log.info("Published message.sent event for message: {}", message.getId());
        } catch (JsonProcessingException e) {
            log.error("Error serializing message event", e);
        }
    }
    
    /**
     * Publish message read event
     */
    public void publishMessageRead(String messageId, String userId) {
        try {
            MessageReadEvent event = new MessageReadEvent(messageId, userId);
            String payload = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(MESSAGE_READ_TOPIC, messageId, payload);
            log.info("Published message.read event for message: {}", messageId);
        } catch (JsonProcessingException e) {
            log.error("Error serializing message read event", e);
        }
    }
    
    /**
     * Publish user online event
     */
    public void publishUserOnline(String userId) {
        try {
            UserStatusEvent event = new UserStatusEvent(userId, true);
            String payload = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(USER_ONLINE_TOPIC, userId, payload);
            log.info("Published user.online event for user: {}", userId);
        } catch (JsonProcessingException e) {
            log.error("Error serializing user online event", e);
        }
    }
    
    /**
     * Publish user offline event
     */
    public void publishUserOffline(String userId) {
        try {
            UserStatusEvent event = new UserStatusEvent(userId, false);
            String payload = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(USER_OFFLINE_TOPIC, userId, payload);
            log.info("Published user.offline event for user: {}", userId);
        } catch (JsonProcessingException e) {
            log.error("Error serializing user offline event", e);
        }
    }
    
    // Event DTOs
    private record MessageReadEvent(String messageId, String userId) {}
    private record UserStatusEvent(String userId, boolean online) {}
}
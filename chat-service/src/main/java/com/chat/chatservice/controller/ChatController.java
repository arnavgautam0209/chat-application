package com.chat.chatservice.controller;

import com.chat.chatservice.service.ChatService;
import com.chat.common.dto.ChatDTO;
import com.chat.common.dto.CreateChatRequest;
import com.chat.common.dto.MessageDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Chat REST Controller
 * 
 * Endpoints:
 * POST   /api/chats - Create new chat
 * GET    /api/chats - Get user's chats
 * GET    /api/chats/{chatId} - Get chat details
 * GET    /api/chats/{chatId}/messages - Get messages with pagination
 */
@RestController
@RequestMapping("/api/chats")
@RequiredArgsConstructor
@Slf4j
public class ChatController {
    
    private final ChatService chatService;
    
    /**
     * Create new chat
     */
    @PostMapping
    public ResponseEntity<ChatDTO> createChat(
            @RequestHeader("X-User-Id") String userId,
            @Valid @RequestBody CreateChatRequest request) {
        
        log.info("Create chat request from user: {}", userId);
        ChatDTO chat = chatService.createChat(UUID.fromString(userId), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(chat);
    }
    
    /**
     * Get user's chats
     */
    @GetMapping
    public ResponseEntity<List<ChatDTO>> getUserChats(
            @RequestHeader("X-User-Id") String userId) {
        
        log.info("Get chats request from user: {}", userId);
        List<ChatDTO> chats = chatService.getUserChats(UUID.fromString(userId));
        return ResponseEntity.ok(chats);
    }
    
    /**
     * Get chat by ID
     */
    @GetMapping("/{chatId}")
    public ResponseEntity<ChatDTO> getChatById(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable String chatId) {
        
        log.info("Get chat {} request from user {}", chatId, userId);
        ChatDTO chat = chatService.getChatById(UUID.fromString(chatId), UUID.fromString(userId));
        return ResponseEntity.ok(chat);
    }
    
    /**
     * Get chat messages with pagination
     */
    @GetMapping("/{chatId}/messages")
    public ResponseEntity<Page<MessageDTO>> getChatMessages(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable String chatId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        
        log.info("Get messages for chat {} (page: {}, size: {})", chatId, page, size);
        Page<MessageDTO> messages = chatService.getChatMessages(
            UUID.fromString(chatId), UUID.fromString(userId), page, size);
        return ResponseEntity.ok(messages);
    }
    
    /**
     * Health check
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Chat Service is running");
    }
}
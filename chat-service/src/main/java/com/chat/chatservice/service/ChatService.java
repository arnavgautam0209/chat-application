package com.chat.chatservice.service;

import com.chat.chatservice.document.Message;
import com.chat.chatservice.entity.Chat;
import com.chat.chatservice.entity.ChatMember;
import com.chat.chatservice.repository.ChatMemberRepository;
import com.chat.chatservice.repository.ChatRepository;
import com.chat.chatservice.repository.MessageRepository;
import com.chat.common.dto.ChatDTO;
import com.chat.common.dto.CreateChatRequest;
import com.chat.common.dto.MessageDTO;
import com.chat.common.exceptions.CustomExceptions;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Chat Service - Core messaging business logic
 * 
 * Interview Talking Points:
 * - Manages chat creation and membership
 * - Handles message storage and retrieval
 * - Validates user permissions before operations
 * - Transactional operations for data consistency
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ChatService {
    
    private final ChatRepository chatRepository;
    private final ChatMemberRepository chatMemberRepository;
    private final MessageRepository messageRepository;
    
    /**
     * Create a new chat (direct or group)
     * 
     * Interview Note: For direct chats, checks if one already exists
     */
    @Transactional
    public ChatDTO createChat(UUID creatorId, CreateChatRequest request) {
        log.info("Creating {} chat by user {}", request.getType(), creatorId);
        
        // For direct chats, check if chat already exists between users
        if (request.getType() == ChatDTO.ChatType.DIRECT) {
            if (request.getMemberIds().size() != 2) {
                throw new CustomExceptions("Direct chat must have exactly 2 members", HttpStatus.BAD_REQUEST);
            }
            
            UUID user1 = UUID.fromString(request.getMemberIds().get(0));
            UUID user2 = UUID.fromString(request.getMemberIds().get(1));
            
            List<UUID> existingChats = chatMemberRepository.findDirectChatBetweenUsers(user1, user2);
            if (!existingChats.isEmpty()) {
                // Chat already exists, return it
                Chat existingChat = chatRepository.findById(existingChats.get(0))
                        .orElseThrow(() -> new CustomExceptions("Chat not found", HttpStatus.NOT_FOUND));
                return toChatDTO(existingChat);
            }
        }
        
        // Create chat
        Chat chat = Chat.builder()
                .type(request.getType())
                .name(request.getName())
                .build();
        
        chat = chatRepository.save(chat);
        
        // Add members
        for (String memberIdStr : request.getMemberIds()) {
            UUID memberId = UUID.fromString(memberIdStr);
            
            ChatMember.Role role = memberId.equals(creatorId) ? 
                    ChatMember.Role.ADMIN : ChatMember.Role.MEMBER;
            
            ChatMember member = ChatMember.builder()
                    .chatId(chat.getId())
                    .userId(memberId)
                    .role(role)
                    .build();
            
            chatMemberRepository.save(member);
        }
        
        log.info("Chat created successfully: {}", chat.getId());
        return toChatDTO(chat);
    }
    
    /**
     * Get all chats for a user
     */
    public List<ChatDTO> getUserChats(UUID userId) {
        log.info("Fetching chats for user: {}", userId);
        
        List<ChatMember> memberships = chatMemberRepository.findByUserId(userId);
        
        return memberships.stream()
                .map(membership -> {
                    Chat chat = chatRepository.findById(membership.getChatId())
                            .orElseThrow(() -> new CustomExceptions("Chat not found", HttpStatus.NOT_FOUND));
                    return toChatDTO(chat);
                })
                .collect(Collectors.toList());
    }
    
    /**
     * Get chat by ID
     */
    public ChatDTO getChatById(UUID chatId, UUID userId) {
        log.info("Fetching chat {} for user {}", chatId, userId);
        
        // Verify user is member of chat
        if (!chatMemberRepository.existsByChatIdAndUserId(chatId, userId)) {
            throw new CustomExceptions("User not member of this chat", HttpStatus.FORBIDDEN);
        }
        
        Chat chat = chatRepository.findById(chatId)
                .orElseThrow(() -> new CustomExceptions("Chat not found", HttpStatus.NOT_FOUND));
        
        return toChatDTO(chat);
    }
    
    /**
     * Get messages in a chat with pagination
     * 
     * Interview Note: Pagination prevents loading millions of messages
     * Frontend can implement infinite scroll
     */
    public Page<MessageDTO> getChatMessages(UUID chatId, UUID userId, int page, int size) {
        log.info("Fetching messages for chat {} (page: {}, size: {})", chatId, page, size);
        
        // Verify user is member
        if (!chatMemberRepository.existsByChatIdAndUserId(chatId, userId)) {
            throw new CustomExceptions("User not member of this chat", HttpStatus.FORBIDDEN);
        }
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Message> messages = messageRepository.findByChatIdOrderByCreatedAtDesc(
                chatId.toString(), pageable);
        
        return messages.map(this::toMessageDTO);
    }
    
    /**
     * Save a message to database
     * 
     * Interview Note: Called after WebSocket sends message
     * Async/event-driven approach would be better for scale
     */
    @Transactional
    public MessageDTO saveMessage(UUID chatId, UUID senderId, String content, 
                                  MessageDTO.MessageType type, String mediaUrl) {
        log.info("Saving message to chat {} from user {}", chatId, senderId);
        
        // Verify user is member
        if (!chatMemberRepository.existsByChatIdAndUserId(chatId, senderId)) {
            throw new CustomExceptions("User not member of this chat", HttpStatus.FORBIDDEN);
        }
        
        // Create message
        Message message = Message.builder()
                .chatId(chatId.toString())
                .senderId(senderId.toString())
                .content(content)
                .type(type)
                .mediaUrl(mediaUrl)
                .status(MessageDTO.MessageStatus.SENT)
                .createdAt(LocalDateTime.now())
                .build();
        
        message = messageRepository.save(message);
        
        // Update chat timestamp
        Chat chat = chatRepository.findById(chatId)
                .orElseThrow(() -> new CustomExceptions("Chat not found", HttpStatus.NOT_FOUND));
        chat.setUpdatedAt(LocalDateTime.now());
        chatRepository.save(chat);
        
        log.info("Message saved: {}", message.getId());
        return toMessageDTO(message);
    }
    
    /**
     * Update message status (DELIVERED, READ)
     * 
     * Interview Note: Called when user sees message (read receipts)
     */
    @Transactional
    public void updateMessageStatus(String messageId, MessageDTO.MessageStatus status) {
        log.info("Updating message {} status to {}", messageId, status);
        
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new CustomExceptions("Message not found", HttpStatus.NOT_FOUND));
        
        message.setStatus(status);
        messageRepository.save(message);
    }
    
    /**
     * Get chat members
     */
    public List<UUID> getChatMembers(UUID chatId) {
        List<ChatMember> members = chatMemberRepository.findByChatId(chatId);
        return members.stream()
                .map(ChatMember::getUserId)
                .collect(Collectors.toList());
    }
    
    /**
     * Convert Chat entity to DTO
     */
    private ChatDTO toChatDTO(Chat chat) {
        List<ChatMember> members = chatMemberRepository.findByChatId(chat.getId());
        List<String> memberIds = members.stream()
                .map(m -> m.getUserId().toString())
                .collect(Collectors.toList());
        
        // Get last message (optional)
        List<Message> lastMessages = messageRepository.findTop50ByChatIdOrderByCreatedAtDesc(
                chat.getId().toString());
        MessageDTO lastMessage = lastMessages.isEmpty() ? null : toMessageDTO(lastMessages.get(0));
        
        return ChatDTO.builder()
                .id(chat.getId().toString())
                .type(chat.getType())
                .name(chat.getName())
                .memberIds(memberIds)
                .lastMessage(lastMessage)
                .createdAt(chat.getCreatedAt())
                .updatedAt(chat.getUpdatedAt())
                .build();
    }
    
    /**
     * Convert Message document to DTO
     */
    private MessageDTO toMessageDTO(Message message) {
        return MessageDTO.builder()
                .id(message.getId())
                .chatId(message.getChatId())
                .senderId(message.getSenderId())
                .content(message.getContent())
                .type(message.getType())
                .mediaUrl(message.getMediaUrl())
                .status(message.getStatus())
                .createdAt(message.getCreatedAt())
                .build();
    }
}
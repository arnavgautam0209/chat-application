package com.chat.user.service;

import com.chat.common.dto.UpdateUserRequest;
import com.chat.common.dto.UserDTO;
import com.chat.common.exceptions.CustomExceptions;
import com.chat.user.entity.User;
import com.chat.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * User Service - Business logic for user profiles
 * 
 * Interview Talking Points:
 * - Handles profile CRUD operations
 * - No authentication logic (that's auth-service's job)
 * - Converts entities to DTOs (never expose entities directly)
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {
    
    private final UserRepository userRepository;
    
    /**
     * Create user profile (called after registration)
     * 
     * Interview Note: In production, this would be triggered by Kafka event
     * from auth-service (event-driven architecture)
     */
    @Transactional
    public UserDTO createUser(UUID userId, String username, String email) {
        log.info("Creating user profile: {}", userId);
        
        if (userRepository.existsById(userId)) {
            throw new CustomExceptions("User already exists", HttpStatus.BAD_REQUEST);
        }
        
        User user = User.builder()
                .id(userId)
                .username(username)
                .email(email)
                .online(false)
                .build();
        
        user = userRepository.save(user);
        return toDTO(user);
    }
    
    /**
     * Get user by ID
     */
    public UserDTO getUserById(UUID userId) {
        log.info("Fetching user: {}", userId);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new CustomExceptions("User not found", HttpStatus.NOT_FOUND));
        
        return toDTO(user);
    }
    
    /**
     * Get user by username
     */
    public UserDTO getUserByUsername(String username) {
        log.info("Fetching user by username: {}", username);
        
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new CustomExceptions("User not found", HttpStatus.NOT_FOUND));
        
        return toDTO(user);
    }
    
    /**
     * Update user profile
     */
    @Transactional
    public UserDTO updateUser(UUID userId, UpdateUserRequest request) {
        log.info("Updating user profile: {}", userId);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new CustomExceptions("User not found", HttpStatus.NOT_FOUND));
        
        // Update username if provided
        if (request.getUsername() != null && !request.getUsername().equals(user.getUsername())) {
            if (userRepository.existsByUsername(request.getUsername())) {
                throw new CustomExceptions("Username already taken", HttpStatus.BAD_REQUEST);
            }
            user.setUsername(request.getUsername());
        }
        
        // Update avatar if provided
        if (request.getAvatarUrl() != null) {
            user.setAvatarUrl(request.getAvatarUrl());
        }
        
        // Update status if provided
        if (request.getStatus() != null) {
            user.setStatus(request.getStatus());
        }
        
        user = userRepository.save(user);
        return toDTO(user);
    }
    
    /**
     * Search users by query string
     */
    public List<UserDTO> searchUsers(String query) {
        log.info("Searching users: {}", query);
        
        List<User> users = userRepository.searchUsers(query);
        return users.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Update user online status
     * 
     * Interview Note: In production, this would be called by presence-service
     * listening to WebSocket connect/disconnect events
     */
    @Transactional
    public void updateOnlineStatus(UUID userId, boolean online) {
        log.info("Updating online status for user {}: {}", userId, online);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new CustomExceptions("User not found", HttpStatus.NOT_FOUND));
        
        user.setOnline(online);
        if (!online) {
            user.setLastSeen(LocalDateTime.now());
        }
        
        userRepository.save(user);
    }
    
    /**
     * Get all online users
     */
    public List<UserDTO> getOnlineUsers() {
        log.info("Fetching online users");
        
        List<User> users = userRepository.findByOnlineTrue();
        return users.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Convert entity to DTO
     * 
     * Interview Note: Mapper pattern - keeps business logic clean
     */
    private UserDTO toDTO(User user) {
        return UserDTO.builder()
                .id(user.getId().toString())
                .username(user.getUsername())
                .email(user.getEmail())
                .avatarUrl(user.getAvatarUrl())
                .status(user.getStatus())
                .online(user.isOnline())
                .lastSeen(user.getLastSeen())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
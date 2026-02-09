package com.chat.user.controller;

import com.chat.common.dto.UpdateUserRequest;
import com.chat.common.dto.UserDTO;
import com.chat.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * User REST Controller
 * 
 * Endpoints:
 * POST   /api/users - Create user profile
 * GET    /api/users/{userId} - Get user by ID
 * GET    /api/users/username/{username} - Get user by username
 * PUT    /api/users/{userId} - Update user profile
 * GET    /api/users/search?q=query - Search users
 * GET    /api/users/online - Get online users
 * PUT    /api/users/{userId}/status - Update online status
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Slf4j
public class UserController {
    
    private final UserService userService;
    
    /**
     * Create user profile
     * 
     * Interview Note: In production, this would be internal endpoint
     * called only by auth-service via Kafka event
     */
    @PostMapping
    public ResponseEntity<UserDTO> createUser(@RequestBody CreateUserRequest request) {
        log.info("Create user request: {}", request.email());
        
        UserDTO user = userService.createUser(
            UUID.fromString(request.userId()),
            request.username(),
            request.email()
        );
        
        return ResponseEntity.status(HttpStatus.CREATED).body(user);
    }
    
    /**
     * Get user by ID
     */
    @GetMapping("/{userId}")
    public ResponseEntity<UserDTO> getUserById(@PathVariable String userId) {
        log.info("Get user request: {}", userId);
        UserDTO user = userService.getUserById(UUID.fromString(userId));
        return ResponseEntity.ok(user);
    }
    
    /**
     * Get user by username
     */
    @GetMapping("/username/{username}")
    public ResponseEntity<UserDTO> getUserByUsername(@PathVariable String username) {
        log.info("Get user by username: {}", username);
        UserDTO user = userService.getUserByUsername(username);
        return ResponseEntity.ok(user);
    }
    
    /**
     * Update user profile
     */
    @PutMapping("/{userId}")
    public ResponseEntity<UserDTO> updateUser(
            @PathVariable String userId,
            @Valid @RequestBody UpdateUserRequest request) {
        log.info("Update user request: {}", userId);
        UserDTO user = userService.updateUser(UUID.fromString(userId), request);
        return ResponseEntity.ok(user);
    }
    
    /**
     * Search users
     */
    @GetMapping("/search")
    public ResponseEntity<List<UserDTO>> searchUsers(@RequestParam("q") String query) {
        log.info("Search users: {}", query);
        List<UserDTO> users = userService.searchUsers(query);
        return ResponseEntity.ok(users);
    }
    
    /**
     * Get online users
     */
    @GetMapping("/online")
    public ResponseEntity<List<UserDTO>> getOnlineUsers() {
        log.info("Get online users request");
        List<UserDTO> users = userService.getOnlineUsers();
        return ResponseEntity.ok(users);
    }
    
    /**
     * Update online status
     */
    @PutMapping("/{userId}/status")
    public ResponseEntity<Void> updateOnlineStatus(
            @PathVariable String userId,
            @RequestParam("online") boolean online) {
        log.info("Update online status: {} - {}", userId, online);
        userService.updateOnlineStatus(UUID.fromString(userId), online);
        return ResponseEntity.ok().build();
    }
    
    /**
     * Health check
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("User Service is running");
    }
    
    // Inner DTOs
    public record CreateUserRequest(
        String userId,
        String username,
        String email
    ) {}
}
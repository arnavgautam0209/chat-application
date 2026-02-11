package com.chat.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserDTO {
    private String id;
    private String username;
    private String email;
    private String avatarUrl;
    private String status;
    private boolean online;
    private LocalDateTime lastSeen;
    private LocalDateTime createdAt;
}

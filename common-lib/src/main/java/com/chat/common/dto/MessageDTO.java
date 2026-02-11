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
public class MessageDTO {
    private String id;
    private String chatId;
    private String senderId;
    private String senderUsername;
    private String content;
    private MessageType type;
    private String mediaUrl;
    private MessageStatus status;
    private LocalDateTime createdAt;

    public enum MessageType {
        TEXT, IMAGE, AUDIO, VIDEO, FILE
    }
    public enum MessageStatus {
        SENT, DELIVERED, READ
    }
}
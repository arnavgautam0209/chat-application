package com.chat.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ChatDTO {
    private String id;
    private ChatType type;
    private String name;
    private List<String> memberIds;
    private MessageDTO lastMessage;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public enum ChatType {
        DIRECT, GROUP
    }
}
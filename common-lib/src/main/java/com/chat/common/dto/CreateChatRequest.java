package com.chat.common.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateChatRequest {
    @NotNull(message = "Chat type is required")
    private ChatDTO.ChatType type;

    @NotEmpty(message = "At least one member is required")
    private List<String> memberIds;
    
    private String name;
}
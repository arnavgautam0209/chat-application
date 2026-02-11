package com.chat.chatservice.document;

import com.chat.common.dto.MessageDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "messages")
@CompoundIndex(name = "chatId_createdAt_idx", def = "{'chatId': 1, 'createdAt': -1}")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Message {
    @Id
    private String id;

    @Indexed
    private String chatId;

    @Indexed
    private String senderId;

    private String content;

    private MessageDTO.MessageType type;

    private String mediaUrl;

    private MessageDTO.MessageStatus status;

    @Indexed
    private LocalDateTime createdAt;
}

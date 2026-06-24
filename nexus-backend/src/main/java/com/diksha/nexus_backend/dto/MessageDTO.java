package com.diksha.nexus_backend.dto;

import com.diksha.nexus_backend.model.Message;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessageDTO {
    private String id;
    private String senderId;
    private String senderUsername;
    private String senderAvatar;
    private String roomId;
    private String content;
    private Message.MessageType messageType;
    private Boolean isGhost;
    private Boolean isRead;
    private LocalDateTime createdAt;
}
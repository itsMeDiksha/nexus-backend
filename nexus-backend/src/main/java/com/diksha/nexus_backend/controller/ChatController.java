package com.diksha.nexus_backend.controller;

import com.diksha.nexus_backend.dto.MessageDTO;
import com.diksha.nexus_backend.model.ChatRoom;
import com.diksha.nexus_backend.model.Message;
import com.diksha.nexus_backend.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    // WebSocket message handler
    @MessageMapping("/chat.send")
    public void sendMessage(@Payload Map<String, String> payload,
                            SimpMessageHeaderAccessor headerAccessor) {
        String username = headerAccessor.getUser().getName();
        String roomId = payload.get("roomId");
        String content = payload.get("content");
        Boolean isGhost = Boolean.parseBoolean(payload.get("isGhost"));

        chatService.sendMessage(roomId, username, content,
                Message.MessageType.TEXT, isGhost);
    }

    // REST - Get messages for a room
    @GetMapping("/api/chat/rooms/{roomId}/messages")
    public ResponseEntity<List<MessageDTO>> getMessages(
            @PathVariable String roomId) {
        return ResponseEntity.ok(chatService.getRoomMessages(roomId));
    }

    // REST - Get all rooms for logged in user
    @GetMapping("/api/chat/rooms")
    public ResponseEntity<List<ChatRoom>> getUserRooms(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(chatService.getUserRooms(userDetails.getUsername()));
    }

    // REST - Create DM room
    @PostMapping("/api/chat/rooms/direct")
    public ResponseEntity<ChatRoom> createDirectRoom(
            @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(
                chatService.createDirectRoom(
                        body.get("userId1"), body.get("userId2")));
    }

    // REST - Create group room
    @PostMapping("/api/chat/rooms/group")
    public ResponseEntity<ChatRoom> createGroupRoom(
            @RequestBody Map<String, Object> body,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(
                chatService.createGroupRoom(
                        (String) body.get("name"),
                        (String) body.get("description"),
                        (String) body.get("creatorId"),
                        (List<String>) body.get("memberIds")));
    }
}
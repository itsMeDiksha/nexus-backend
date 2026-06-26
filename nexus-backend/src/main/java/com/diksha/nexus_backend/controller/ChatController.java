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
import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin(origins = "*", allowedHeaders = "*")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @MessageMapping("/chat.send")
    public void sendMessage(@Payload Map<String, String> payload,
                            SimpMessageHeaderAccessor headerAccessor) {
        try {
            Principal principal = headerAccessor.getUser();
            if (principal == null) {
                System.out.println("ERROR: No principal found in WebSocket session!");
                return;
            }
            String username = principal.getName();
            String roomId = payload.get("roomId");
            String content = payload.get("content");
            Boolean isGhost = Boolean.parseBoolean(payload.get("isGhost"));

            System.out.println("Message from: " + username + " to room: " + roomId);
            chatService.sendMessage(roomId, username, content,
                    Message.MessageType.TEXT, isGhost);
        } catch (Exception e) {
            System.out.println("Error sending message: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @GetMapping("/api/chat/rooms/{roomId}/messages")
    public ResponseEntity<List<MessageDTO>> getMessages(
            @PathVariable String roomId) {
        return ResponseEntity.ok(chatService.getRoomMessages(roomId));
    }

    @GetMapping("/api/chat/rooms")
    public ResponseEntity<List<ChatRoom>> getUserRooms(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(chatService.getUserRooms(userDetails.getUsername()));
    }

    @PostMapping("/api/chat/rooms/direct")
    public ResponseEntity<ChatRoom> createDirectRoom(
            @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(
                chatService.createDirectRoom(
                        body.get("userId1"), body.get("userId2")));
    }

    @PostMapping("/api/chat/rooms/group")
    public ResponseEntity<ChatRoom> createGroupRoom(
            @RequestBody Map<String, Object> body) {
        return ResponseEntity.ok(
                chatService.createGroupRoom(
                        (String) body.get("name"),
                        (String) body.get("description"),
                        (String) body.get("creatorId"),
                        (List<String>) body.get("memberIds")));
    }
}
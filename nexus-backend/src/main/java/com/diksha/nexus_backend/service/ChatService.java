package com.diksha.nexus_backend.service;

import com.diksha.nexus_backend.dto.MessageDTO;
import com.diksha.nexus_backend.model.ChatRoom;
import com.diksha.nexus_backend.model.Message;
import com.diksha.nexus_backend.model.User;
import com.diksha.nexus_backend.repository.ChatRoomRepository;
import com.diksha.nexus_backend.repository.MessageRepository;
import com.diksha.nexus_backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final MessageRepository messageRepository;
    private final ChatRoomRepository chatRoomRepository;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public MessageDTO sendMessage(String roomId, String senderUsername,
                                  String content, Message.MessageType type,
                                  Boolean isGhost) {
        User sender = userRepository.findByUsername(senderUsername)
                .orElseThrow(() -> new RuntimeException("User not found"));

        ChatRoom room = chatRoomRepository.findById(roomId)
                .orElseThrow(() -> new RuntimeException("Room not found"));

        Message message = Message.builder()
                .sender(sender)
                .roomId(roomId)
                .content(content)
                .messageType(type)
                .isGhost(isGhost != null ? isGhost : false)
                .build();

        messageRepository.save(message);

        // Award XP for sending a message
        sender.setXpPoints(sender.getXpPoints() + 5);
        checkLevelUp(sender);
        userRepository.save(sender);

        MessageDTO dto = toDTO(message);

        // Broadcast to room
        messagingTemplate.convertAndSend("/topic/room." + roomId, dto);

        return dto;
    }

    public List<MessageDTO> getRoomMessages(String roomId) {
        return messageRepository
                .findByRoomIdAndIsDeletedFalseOrderByCreatedAtAsc(roomId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public ChatRoom createDirectRoom(String userId1, String userId2) {
        return chatRoomRepository.findDirectRoom(userId1, userId2)
                .orElseGet(() -> {
                    User user1 = userRepository.findById(userId1)
                            .orElseThrow(() -> new RuntimeException("User not found"));
                    User user2 = userRepository.findById(userId2)
                            .orElseThrow(() -> new RuntimeException("User not found"));

                    Set<User> members = new HashSet<>();
                    members.add(user1);
                    members.add(user2);

                    ChatRoom room = ChatRoom.builder()
                            .roomType(ChatRoom.RoomType.DIRECT)
                            .members(members)
                            .build();

                    return chatRoomRepository.save(room);
                });
    }

    public ChatRoom createGroupRoom(String name, String description,
                                    String creatorId, List<String> memberIds) {
        User creator = userRepository.findById(creatorId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Set<User> members = new HashSet<>();
        members.add(creator);

        memberIds.forEach(id -> userRepository.findById(id)
                .ifPresent(members::add));

        ChatRoom room = ChatRoom.builder()
                .name(name)
                .description(description)
                .roomType(ChatRoom.RoomType.GROUP)
                .createdBy(creator)
                .members(members)
                .build();

        return chatRoomRepository.save(room);
    }

    public List<ChatRoom> getUserRooms(String userId) {
        return chatRoomRepository.findByMembersId(userId);
    }

    private void checkLevelUp(User user) {
        int newLevel = (user.getXpPoints() / 100) + 1;
        if (newLevel > user.getLevel()) {
            user.setLevel(newLevel);
        }
    }

    public MessageDTO toDTO(Message message) {
        return MessageDTO.builder()
                .id(message.getId())
                .senderId(message.getSender().getId())
                .senderUsername(message.getSender().getUsername())
                .senderAvatar(message.getSender().getAvatarUrl())
                .roomId(message.getRoomId())
                .content(message.getContent())
                .messageType(message.getMessageType())
                .isGhost(message.getIsGhost())
                .isRead(message.getIsRead())
                .createdAt(message.getCreatedAt())
                .build();
    }
}
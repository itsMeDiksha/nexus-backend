package com.diksha.nexus_backend.repository;

import com.diksha.nexus_backend.model.ChatRoom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ChatRoomRepository extends JpaRepository<ChatRoom, String> {

    List<ChatRoom> findByMembersId(String userId);

    @Query("SELECT r FROM ChatRoom r WHERE r.roomType = 'DIRECT' AND :userId1 MEMBER OF r.members AND :userId2 MEMBER OF r.members")
    Optional<ChatRoom> findDirectRoom(String userId1, String userId2);

    List<ChatRoom> findByRoomTypeAndMembersId(ChatRoom.RoomType roomType, String userId);
}
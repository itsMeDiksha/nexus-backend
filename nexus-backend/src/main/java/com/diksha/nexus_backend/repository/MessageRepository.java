package com.diksha.nexus_backend.repository;

import com.diksha.nexus_backend.model.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, String> {
    List<Message> findByRoomIdOrderByCreatedAtAsc(String roomId);
    List<Message> findByRoomIdAndIsDeletedFalseOrderByCreatedAtAsc(String roomId);
}
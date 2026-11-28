package com.term.driveshare.message;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
 
public interface MessageRepo extends JpaRepository<MessageModel,Long> {
    List<MessageModel> findBySenderUserIdAndReceiverUserId(
            Long senderId,
            Long receiverId);

    List<MessageModel> findByReceiverUserId(
            Long receiverId);
            @Query("""
                SELECT m
                FROM MessageModel m
                WHERE
                (m.sender.userId = :user1
                AND m.receiver.userId = :user2)
                OR
                (m.sender.userId = :user2
                AND m.receiver.userId = :user1)
                ORDER BY m.sentAt
                """)
            List<MessageModel> getConversation(
                Long user1,
                Long user2);
}

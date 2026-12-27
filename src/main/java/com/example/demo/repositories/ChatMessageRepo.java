
package com.example.demo.repositories;

import com.example.demo.models.ChatMessage;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatMessageRepo
        extends JpaRepository<ChatMessage, Integer> {

    // Get all messages in a conversation
    List<ChatMessage> findByConversation_IdOrderBySentAtAsc(
            Integer conversationId
    );

    // Count unread messages sent by one user to another
    @Query("""
        SELECT COUNT(m)
        FROM ChatMessage m
        WHERE m.sender.id = :senderId
          AND m.seen = false
          AND (
              (m.conversation.userOne.id = :receiverId
               AND m.conversation.userTwo.id = :senderId)
              OR
              (m.conversation.userTwo.id = :receiverId
               AND m.conversation.userOne.id = :senderId)
          )
        """)
    Integer countUnreadMessagesFromSenderToReceiver(
            @Param("senderId") Integer senderId,
            @Param("receiverId") Integer receiverId
    );

    // People this user has exchanged at least one message with
    @Query("""
        SELECT COUNT(DISTINCT m.conversation.id)
        FROM ChatMessage m
        WHERE m.conversation.userOne.id = :userId
           OR m.conversation.userTwo.id = :userId
        """)
    long countConnections(@Param("userId") Integer userId);

    @Query("""
        SELECT COUNT(m)
        FROM ChatMessage m
        WHERE m.sender.id <> :userId
          AND (m.conversation.userOne.id = :userId
               OR m.conversation.userTwo.id = :userId)
        """)
    long countReceived(@Param("userId") Integer userId);
}

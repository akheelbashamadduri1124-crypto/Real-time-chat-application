package com.chatapp.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.chatapp.entity.Conversation;

public interface ConversationRepository
        extends JpaRepository<Conversation, Long> {

    @Query("""
            SELECT c
            FROM Conversation c
            JOIN c.participants p1
            JOIN c.participants p2
            WHERE p1.user.id = :user1Id
            AND p2.user.id = :user2Id
            """)
    List<Conversation> findConversationBetweenUsers(
            @Param("user1Id") Long user1Id,
            @Param("user2Id") Long user2Id
    );
}
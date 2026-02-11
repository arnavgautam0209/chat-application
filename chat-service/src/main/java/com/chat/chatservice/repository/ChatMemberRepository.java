package com.chat.chatservice.repository;

import com.chat.chatservice.entity.ChatMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ChatMemberRepository extends JpaRepository<ChatMember, UUID> {
    List<ChatMember> findByChatId(UUID chatId);

    List<ChatMember> findByUserId(UUID userId);

    boolean existsByChatIdAndUserId(UUID chatId, UUID userId);

    @Query("SELECT cm1.chatId FROM ChatMember cm1 " +
           "JOIN ChatMember cm2 ON cm1.chatId = cm2.chatId " +
           "JOIN Chat c ON c.id = cm1.chatId " +
           "WHERE cm1.userId = :user1Id AND cm2.userId = :user2Id " +
           "AND c.type = 'DIRECT' " +
           "GROUP BY cm1.chatId " +
           "HAVING COUNT(DISTINCT cm1.userId) = 2")
    List<UUID> findDirectChatBetweenUsers(@Param("user1Id") UUID user1Id, 
                                          @Param("user2Id") UUID user2Id);
}

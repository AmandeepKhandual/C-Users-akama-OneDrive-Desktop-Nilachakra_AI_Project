package com.nilachakra.data.repository;

import com.nilachakra.data.DTO.QuestionAnswerProjectionDTO;
import com.nilachakra.data.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatMessageRepo extends JpaRepository<ChatMessage, Long> {
    List<ChatMessage> findByConversationId(Long conversationId);

    @Query(value = "SELECT c.query, c.answer " +
            "FROM chat_message c " +
            "WHERE c.created_by = :userName AND c.conversation_id = :conversationId " +
            "ORDER BY c.chat_id DESC " +
            "LIMIT :limit",
            nativeQuery = true)
    List<QuestionAnswerProjectionDTO> getLastChatBasedOnLimit(@Param("conversationId") Long conversationId,
                                                              @Param("userName") String userName,
                                                              @Param("limit") int limit);


    void deleteByConversationId(Long conversationId);
}

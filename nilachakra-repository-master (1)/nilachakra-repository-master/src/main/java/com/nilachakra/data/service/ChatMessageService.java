package com.nilachakra.data.service;

import com.nilachakra.data.DTO.*;

import java.util.List;

public interface ChatMessageService {
    ChatMessageResponseDTO addMessage(ChatMessageRequestDTO chatMessageRequestDTO);

    List<ChatHistoryDTO> getChatMessageByConversationId(Long conversationId);

    List<QuestionAnswerResponseDTO> getConversationHistory(QuestionAnswerRequestDTO questionAnswerRequestDTO);

    Boolean deleteChatByConversationId(Long conversationId);
}

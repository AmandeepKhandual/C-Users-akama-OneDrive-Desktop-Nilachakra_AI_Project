package com.nilachakra.data.service;

import com.nilachakra.data.DTO.ConversationHistoryDTO;

import java.util.List;

public interface ConversationService {
    List<ConversationHistoryDTO> getConversationByUserName(String userName);

    Boolean renameTitle(Long conversationId, String newTitle);
}

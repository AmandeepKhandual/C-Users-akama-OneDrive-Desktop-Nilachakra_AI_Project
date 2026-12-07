package com.nilachakra.ops.service;

import com.nilachakra.ops.dto.ChatHistoryDTO;
import com.nilachakra.ops.dto.ChatMessageRequestDTO;
import com.nilachakra.ops.dto.ChatMessageResponseDTO;
import reactor.core.publisher.Mono;

import java.util.List;

public interface ChatMessageService {
    Mono<ChatMessageResponseDTO> addMessage(ChatMessageRequestDTO chatMessageRequestDTO);

    Mono<List<ChatHistoryDTO>> getChatMessageByConversationId(Long conversationId);

    Mono<Boolean> deleteChatByConversationId(Long conversationId);

}

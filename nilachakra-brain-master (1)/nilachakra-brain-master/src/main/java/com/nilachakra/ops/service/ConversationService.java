package com.nilachakra.ops.service;

import com.nilachakra.ops.dto.ConversationHistoryDTO;
import reactor.core.publisher.Mono;

import java.util.List;

public interface ConversationService {
    Mono<List<ConversationHistoryDTO>> getConversationByUserName(String userName);

    Mono<Boolean> renameTitle(Long conversationId, String newTitle);

}

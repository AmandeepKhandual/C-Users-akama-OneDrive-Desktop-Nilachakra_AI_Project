package com.nilachakra.ops.serviceimpl;

import com.nilachakra.ops.dto.ChatHistoryDTO;
import com.nilachakra.ops.dto.ChatMessageRequestDTO;
import com.nilachakra.ops.dto.ChatMessageResponseDTO;
import com.nilachakra.ops.feign.ReposServiceClient;
import com.nilachakra.ops.service.ChatMessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ChatMessageServiceImpl implements ChatMessageService {
    private final ReposServiceClient reposServiceClient;

    @Override
    public Mono<ChatMessageResponseDTO> addMessage(ChatMessageRequestDTO chatMessageRequestDTO) {
        return Mono.fromCallable(() -> reposServiceClient.addMessage(chatMessageRequestDTO).getBody())
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<List<ChatHistoryDTO>> getChatMessageByConversationId(Long conversationId) {
        return Mono.fromCallable(() -> reposServiceClient.getChatMessageByConversationId(conversationId).getBody())
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<Boolean> deleteChatByConversationId(Long conversationId) {
        return Mono.fromCallable(() -> reposServiceClient.deleteChatByConversationId(conversationId).getBody())
                .subscribeOn(Schedulers.boundedElastic());
    }
}

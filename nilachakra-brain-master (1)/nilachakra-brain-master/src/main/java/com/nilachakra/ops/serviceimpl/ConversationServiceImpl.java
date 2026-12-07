package com.nilachakra.ops.serviceimpl;

import com.nilachakra.ops.dto.ConversationHistoryDTO;
import com.nilachakra.ops.feign.ReposServiceClient;
import com.nilachakra.ops.service.ConversationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ConversationServiceImpl implements ConversationService {
    private final ReposServiceClient reposServiceClient;

    @Override
    public Mono<List<ConversationHistoryDTO>> getConversationByUserName(String userName) {
        return Mono.fromCallable(() -> reposServiceClient.getConversationByUserName(userName).getBody())
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<Boolean> renameTitle(Long conversationId, String newTitle) {
        return Mono.fromCallable(() -> reposServiceClient.renameTitle(conversationId, newTitle).getBody())
                .subscribeOn(Schedulers.boundedElastic());
    }
}

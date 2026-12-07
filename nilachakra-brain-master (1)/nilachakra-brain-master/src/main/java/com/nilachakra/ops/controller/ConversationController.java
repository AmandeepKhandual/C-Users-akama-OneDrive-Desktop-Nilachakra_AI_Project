package com.nilachakra.ops.controller;

import com.nilachakra.ops.dto.ConversationHistoryDTO;
import com.nilachakra.ops.service.ConversationService;
import com.nilachakra.ops.util.GlobalResponseHandler;
import com.nilachakra.ops.util.TraceUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/conversations")
@RequiredArgsConstructor
public class ConversationController {
    private final ConversationService conversationService;

    @GetMapping
    public Mono<GlobalResponseHandler<List<ConversationHistoryDTO>>> getConversationByUserName(@RequestParam(name = "userName") String userName) {
        String tracId = TraceUtil.generateTraceId();
        return conversationService.getConversationByUserName(userName)
                .map(conversation -> GlobalResponseHandler.success(
                        conversation,
                        "Conversation Fetched successfully",
                        HttpStatus.OK.value(),
                        tracId
                ));
    }

    @PutMapping(value = "/rename", params = {"conversationId", "newTitle"})
    public Mono<GlobalResponseHandler<Boolean>> renameTitle(Long conversationId, String newTitle) {
        String tracId = TraceUtil.generateTraceId();
        return conversationService.renameTitle(conversationId, newTitle)
                .map(conversation -> GlobalResponseHandler.success(
                        conversation,
                        "Renamed Successfully",
                        HttpStatus.OK.value(),
                        tracId
                ));
    }
}

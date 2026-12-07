package com.nilachakra.ops.controller;

import com.nilachakra.ops.dto.ChatHistoryDTO;
import com.nilachakra.ops.service.ChatMessageService;
import com.nilachakra.ops.util.GlobalResponseHandler;
import com.nilachakra.ops.util.TraceUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/chats")
@RequiredArgsConstructor
public class ChatMessageController {

    private final ChatMessageService chatMessageService;

    @GetMapping("/{conversationId}")
    public Mono<GlobalResponseHandler<List<ChatHistoryDTO>>> getChatMessageByConversationId(@PathVariable Long conversationId) {
        String traceId = TraceUtil.generateTraceId();
        return chatMessageService.getChatMessageByConversationId(conversationId)
                .map(chats -> GlobalResponseHandler.success(
                        chats,
                        "Chat fetched successfully",
                        HttpStatus.OK.value(),
                        traceId
                ));
    }

    @DeleteMapping("/delete/{conversationId}")
    public Mono<GlobalResponseHandler<Boolean>> deleteChatByConversationId(@PathVariable Long conversationId) {
        String traceId = TraceUtil.generateTraceId();
        return chatMessageService.deleteChatByConversationId(conversationId)
                .map(deleted -> GlobalResponseHandler.success(
                        deleted,
                        "Chat deleted successfully",
                        HttpStatus.OK.value(),
                        traceId
                ));
    }
}

package com.nilachakra.data.controller;

import com.nilachakra.data.DTO.*;
import com.nilachakra.data.service.ChatMessageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/chats")
public class ChatMessageController {
    private final ChatMessageService chatMessageService;

    @PostMapping
    public ResponseEntity<ChatMessageResponseDTO> addMessage(
            @RequestBody ChatMessageRequestDTO chatMessageRequestDTO) {
        ChatMessageResponseDTO response = chatMessageService.addMessage(chatMessageRequestDTO);
        log.info("Chat message added successfully for conversationId: {}", response.getConversationId());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{conversationId}")
    public ResponseEntity<List<ChatHistoryDTO>> getChatMessageByConversationId(
            @PathVariable Long conversationId) {
        List<ChatHistoryDTO> chatHistory = chatMessageService.getChatMessageByConversationId(conversationId);
        if (chatHistory.isEmpty()) {
            log.warn("No chat messages found for conversationId: {}", conversationId);
            return ResponseEntity.noContent().build();
        }
        log.info("Returning {} chat messages for conversationId: {}", chatHistory.size(), conversationId);
        return ResponseEntity.ok(chatHistory);
    }

    @PostMapping("/messages")
    public ResponseEntity<List<QuestionAnswerResponseDTO>> getConversationHistory(@RequestBody QuestionAnswerRequestDTO questionAnswerRequestDTO) {
        List<QuestionAnswerResponseDTO> messagesList = chatMessageService.getConversationHistory(questionAnswerRequestDTO);
        if (messagesList.isEmpty()) {
            log.warn("No messages found for user: {}", questionAnswerRequestDTO.getUserName());
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(messagesList);
    }

    @DeleteMapping("/delete/{conversationId}")
    public ResponseEntity<Boolean> deleteChatByConversationId(@PathVariable Long conversationId) {
        boolean deleted = chatMessageService.deleteChatByConversationId(conversationId);
        if (deleted) {
            log.info("Successfully deleted conversation with ID: {}", conversationId);
            return ResponseEntity.ok(true);
        } else {
            log.warn("No conversation deleted for ID: {}", conversationId);
            return ResponseEntity.noContent().build();
        }
    }
}

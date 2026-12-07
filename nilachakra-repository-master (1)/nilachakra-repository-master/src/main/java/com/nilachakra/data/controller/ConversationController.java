package com.nilachakra.data.controller;

import com.nilachakra.data.DTO.ConversationHistoryDTO;
import com.nilachakra.data.exception.ElementNotFoundException;
import com.nilachakra.data.service.ConversationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/conversations")
@Slf4j
public class ConversationController {
    private final ConversationService conversationService;

    @GetMapping
    public ResponseEntity<List<ConversationHistoryDTO>> getConversationByUserName(
            @RequestParam(name = "userName") String userName) {
        List<ConversationHistoryDTO> conversations = conversationService.getConversationByUserName(userName);
        if (conversations.isEmpty()) {
            log.warn("No conversations found for user: {}", userName);
            throw new ElementNotFoundException("No conversations found for user: " + userName);
        }
        log.info("Returning {} conversations for user: {}", conversations.size(), userName);
        return ResponseEntity.ok(conversations);
    }

    //rename?conversationId=123&newTitle=NewTitle
    @PutMapping(value = "/rename", params = {"conversationId", "newTitle"})
    public ResponseEntity<Boolean> renameTitle(@RequestParam Long conversationId, @RequestParam String newTitle) {
        if (conversationId == null || newTitle == null || newTitle.isBlank()) {
            return ResponseEntity.badRequest().body(false);
        }
        boolean renamed = conversationService.renameTitle(conversationId, newTitle);
        return renamed ? ResponseEntity.ok(true) : ResponseEntity.noContent().build();
    }

}

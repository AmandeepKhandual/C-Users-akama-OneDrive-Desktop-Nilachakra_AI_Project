package com.nilachakra.data.serviceImpl;

import com.nilachakra.data.DTO.ConversationHistoryDTO;
import com.nilachakra.data.entity.Conversation;
import com.nilachakra.data.exception.ElementNotFoundException;
import com.nilachakra.data.repository.ConversationRepo;
import com.nilachakra.data.service.ConversationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ConversationServiceImpl implements ConversationService {
    private final ConversationRepo conversationRepo;

    @Override
    public List<ConversationHistoryDTO> getConversationByUserName(String userName) {
        return conversationRepo.findByUserName(userName)
                .stream()
                .sorted(Comparator.comparing(Conversation::getLastMessageOn).reversed())
                .map(conversation -> ConversationHistoryDTO.builder()
                        .conversationId(conversation.getId())
                        .title(conversation.getTitle())
                        .userName(conversation.getUserName())
                        .lastMessageOn(conversation.getLastMessageOn())
                        .status(String.valueOf(conversation.getStatus()))
                        .build())
                .toList();
    }

    @Override
    public Boolean renameTitle(Long conversationId, String newTitle) {
        Conversation conversation = conversationRepo.findById(conversationId)
                .orElseThrow(() -> new ElementNotFoundException("Id not found for rename title: " + conversationId));

        if (newTitle != null && !newTitle.isBlank()) {
            conversation.setTitle(newTitle);
            conversationRepo.save(conversation);
            return true;
        }
        return false;
    }
}

package com.nilachakra.data.serviceImpl;

import com.nilachakra.data.DTO.*;
import com.nilachakra.data.entity.ChatMessage;
import com.nilachakra.data.entity.Conversation;
import com.nilachakra.data.entity.ModelDetails;
import com.nilachakra.data.enums.ConversationStatus;
import com.nilachakra.data.exception.ElementNotFoundException;
import com.nilachakra.data.repository.ChatMessageRepo;
import com.nilachakra.data.repository.ConversationRepo;
import com.nilachakra.data.repository.ModelDetailsRepo;
import com.nilachakra.data.service.ChatMessageService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChatMessageServiceImpl implements ChatMessageService {
    private final ChatMessageRepo chatMessageRepo;
    private final ConversationRepo conversationRepo;
    private final ModelDetailsRepo modelDetailsRepo;

    @Override
    @Transactional
    public ChatMessageResponseDTO addMessage(ChatMessageRequestDTO chatMessageRequestDTO) {
        Conversation conversation;
        System.out.println("chatMessageRequestDTO"+chatMessageRequestDTO.getTitle());
        if (chatMessageRequestDTO.getConversationId() != null) {
            conversation = conversationRepo.findById(chatMessageRequestDTO.getConversationId())
                    .orElseThrow(() -> {
                        log.error("Conversation not found for id={}", chatMessageRequestDTO.getConversationId());
                        return new RuntimeException("Conversation not found");
                    });
            log.info("Continuing existing conversation");
        } else {
            conversation = new Conversation();
            conversation.setTitle(chatMessageRequestDTO.getTitle());
            conversation.setUserName(chatMessageRequestDTO.getUserName());
            conversation.setStatus(ConversationStatus.ACTIVE);
            conversation.setLastMessageOn(LocalDateTime.now());
            conversation.setCreatedBy(chatMessageRequestDTO.getUserName());
            conversation = conversationRepo.save(conversation);
            log.info("Created new conversation");
        }
        ChatMessage savedChatMessage = addNewChat(conversation, chatMessageRequestDTO);
        chatMessageRepo.save(savedChatMessage);

        //update conversation metadata
        conversation.setLastMessageOn(LocalDateTime.now());
        conversation.setTotalTokens(chatMessageRequestDTO.getTotalToken());
        Conversation savedConversation = conversationRepo.save(conversation);
        log.info("Updated conversation metadata: id={}, totalTokens={}", savedConversation.getId(), savedConversation.getTotalTokens());
        return ChatMessageResponseDTO.builder()
                .title(savedConversation.getTitle())
                .conversationId(savedConversation.getId())
                .totalToken(savedChatMessage.getTotalToken()).build();
    }

    private ChatMessage addNewChat(Conversation conversation, ChatMessageRequestDTO chatMessageRequestDTO) {
        ChatMessage chatMessage = new ChatMessage();
        chatMessage.setConversation(conversation);
        chatMessage.setQuery(chatMessageRequestDTO.getQuery());
        chatMessage.setAnswer(chatMessageRequestDTO.getAnswer());
        chatMessage.setInputToken(chatMessageRequestDTO.getInputToken());
        chatMessage.setOutPutToken(chatMessageRequestDTO.getOutPutToken());
        chatMessage.setTotalToken(chatMessageRequestDTO.getTotalToken());
        chatMessage.setCreatedBy(chatMessageRequestDTO.getUserName());
        ModelDetails model = modelDetailsRepo.findById(
                chatMessageRequestDTO.getModelId()).orElseThrow(() -> new RuntimeException("Model not found"));
        chatMessage.setModel(model);
        return chatMessage;
    }

    private String createTitle(String query) {
        if (query == null || query.isBlank()) {
            return "New Chat";
        }
        int maxLength = 20;
        String trimmedQuery = query.length() > maxLength ? query.substring(0, maxLength) : query;
        trimmedQuery = trimmedQuery.replaceAll("\\s+", " ").trim();
        return trimmedQuery;
    }

    @Override
    public List<ChatHistoryDTO> getChatMessageByConversationId(Long conversationId) {
        List<ChatMessage> chatMessagesList = chatMessageRepo.findByConversationId(conversationId);
        return chatMessagesList.stream()
                .map(chatMessage -> ChatHistoryDTO.builder()
                        .chatId(chatMessage.getChatId())
                        .conversationId(chatMessage.getConversation().getId())
                        .query(chatMessage.getQuery())
                        .answer(chatMessage.getAnswer())
                        .modelName(chatMessage.getModel().getModelName())
                        .inputToken(chatMessage.getInputToken())
                        .outputToken(chatMessage.getOutPutToken())
                        .createdBy(chatMessage.getCreatedBy())
                        .createdOn(chatMessage.getCreatedOn()).build()
                ).toList();
    }

    @Override
    public List<QuestionAnswerResponseDTO> getConversationHistory(QuestionAnswerRequestDTO questionAnswerRequestDTO) {
        int querySize = modelDetailsRepo.findByModelName(questionAnswerRequestDTO.getModelName())
                .map(ModelDetails::getQuerySize)
                .orElse(1);
        List<QuestionAnswerProjectionDTO> chatHistory =
                chatMessageRepo.getLastChatBasedOnLimit(questionAnswerRequestDTO.getConversationId(), questionAnswerRequestDTO.getUserName(), querySize);

        List<QuestionAnswerResponseDTO> messages = new ArrayList<>();

        for (QuestionAnswerProjectionDTO qa : chatHistory) {
            if (qa.getQuery() != null && !qa.getQuery().isEmpty()) {
                messages.add(new QuestionAnswerResponseDTO("user", qa.getQuery()));
            }
            if (qa.getAnswer() != null && !qa.getAnswer().isEmpty()) {
                messages.add(new QuestionAnswerResponseDTO("assistant", qa.getAnswer()));
            }
        }
        return messages;
    }

    @Override
    @Transactional
    public Boolean deleteChatByConversationId(Long conversationId) {
        if (conversationId == null) {
            throw new IllegalArgumentException("Conversation ID cannot be null");
        }
        boolean exists = conversationRepo.existsById(conversationId);
        if (!exists) {
            throw new ElementNotFoundException("Conversation not found with ID: " + conversationId);
        }
        chatMessageRepo.deleteByConversationId(conversationId);
        conversationRepo.deleteById(conversationId);
        return true;
    }
}

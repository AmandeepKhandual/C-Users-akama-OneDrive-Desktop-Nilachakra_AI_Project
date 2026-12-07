package com.nilachakra.data.DTO;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class ConversationDTO {
    private String title;
    private Long userId;
    private List<ChatMessageDTO> messages = new ArrayList<>();
    private LocalDateTime lastMessageOn;
    private Long totalTokens;
}

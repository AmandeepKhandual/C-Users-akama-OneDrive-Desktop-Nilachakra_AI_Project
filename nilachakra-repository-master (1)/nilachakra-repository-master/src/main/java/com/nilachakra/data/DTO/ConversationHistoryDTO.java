package com.nilachakra.data.DTO;

import com.nilachakra.data.entity.ChatMessage;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class ConversationHistoryDTO {
    private Long conversationId;
    private String title;
    private String userName;
    private LocalDateTime lastMessageOn;
    private String status;
}

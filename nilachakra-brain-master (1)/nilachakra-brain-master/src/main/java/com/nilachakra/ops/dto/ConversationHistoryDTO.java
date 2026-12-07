package com.nilachakra.ops.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ConversationHistoryDTO {
    private Long conversationId;
    private String title;
    private String userName;
    private LocalDateTime lastMessageOn;
    private String status;
}

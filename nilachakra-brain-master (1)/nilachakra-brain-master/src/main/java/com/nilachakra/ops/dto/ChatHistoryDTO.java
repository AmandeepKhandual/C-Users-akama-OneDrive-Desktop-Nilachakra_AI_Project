package com.nilachakra.ops.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ChatHistoryDTO {
    private Long chatId;
    private Long conversationId;
    private String query;
    private String answer;
    private String modelName;
    private Long inputToken;
    private Long outputToken;
    private Long totalToken;
    private String createdBy;
    private LocalDateTime createdOn;
}

package com.nilachakra.ops.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ChatMessageResponseDTO {
    private Long conversationId;
    private String title;
    private Long totalToken;
}


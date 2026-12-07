package com.nilachakra.data.DTO;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ChatMessageResponseDTO {
    private Long conversationId;
    private String title;
    private Long totalToken;
}


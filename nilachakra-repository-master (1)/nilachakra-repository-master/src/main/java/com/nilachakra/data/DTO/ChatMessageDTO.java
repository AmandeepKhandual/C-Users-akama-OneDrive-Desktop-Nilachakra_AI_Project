package com.nilachakra.data.DTO;

import com.nilachakra.data.entity.Conversation;
import lombok.Data;

@Data
public class ChatMessageDTO {
    private Conversation conversationId;
    private String query;
    private String answer;
    private String modelFamily;
    private String modelId;
    private Long inputToken;
    private Long outPutToken;
    private Long totalToken;
}

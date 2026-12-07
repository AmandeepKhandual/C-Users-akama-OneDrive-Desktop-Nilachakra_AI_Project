package com.nilachakra.ops.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ChatMessageRequestDTO {
    private String query;
    private String answer;
    private Long conversationId;
    private String modelFamily;
    private Long modelId;
    private Long inputToken;
    private Long outPutToken;
    private Long totalToken;
    private String userName;
    private String title;
}


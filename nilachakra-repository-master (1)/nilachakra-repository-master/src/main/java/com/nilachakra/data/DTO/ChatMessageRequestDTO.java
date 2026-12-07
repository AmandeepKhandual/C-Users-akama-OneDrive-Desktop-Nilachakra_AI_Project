package com.nilachakra.data.DTO;

import lombok.Data;

@Data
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


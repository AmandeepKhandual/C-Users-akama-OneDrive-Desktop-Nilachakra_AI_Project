package com.nilachakra.ops.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
public class OpenRouterIntegrationResponseDTO {
    private String query;
    private String answer;
    private String modelName;
    private Long inputToken;
    private Long outPutToken;
    private Long totalToken;
    private Long conversationId;
    private String title;
    private String error;
    private String streamId;
    private List<String> followUps;
}

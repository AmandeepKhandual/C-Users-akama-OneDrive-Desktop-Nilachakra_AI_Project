package com.nilachakra.ops.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class OpenRouterIntegrationRequestDTO {
    private String query;
    private Long conversationId;
    private String modelName;
    private Long modelId;
    private String userName;
    private Boolean isStreaming = false;
}

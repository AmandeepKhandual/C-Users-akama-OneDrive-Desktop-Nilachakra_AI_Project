package com.nilachakra.ops.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class OpenRouterIntegrationMapper {
    private String id;
    private String provider;
    private String model;
    private List<Choices> choices;
    private Usage usage;

    @Data
    public static class Choices {
        private Integer index;
        private Message message;
    }

    @Data
    public static class Message {
        private String role;
        private String content;
    }

    @Data
    public static class Usage {
        @JsonProperty("prompt_tokens")
        private Long promptTokens;
        @JsonProperty("completion_tokens")
        private Long completionTokens;
        @JsonProperty("total_tokens")
        private Long totalTokens;
    }
}

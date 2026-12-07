package com.nilachakra.ops.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "open-router")
@Data
public class OpenRouterProperties {
    private String baseUrl;
    private String apiKey;
    private String uri;
}

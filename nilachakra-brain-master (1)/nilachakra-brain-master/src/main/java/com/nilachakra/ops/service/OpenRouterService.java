package com.nilachakra.ops.service;

import com.nilachakra.ops.dto.OpenRouterIntegrationResponseDTO;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Map;

public interface OpenRouterService {
    <T> Mono<T> getModelResponse(Map<String, Object> request, Class<T> response);

    Flux<OpenRouterIntegrationResponseDTO> streamQuery(Map<String, Object> request, String streamId);

    void stopStream(String streamId);
}

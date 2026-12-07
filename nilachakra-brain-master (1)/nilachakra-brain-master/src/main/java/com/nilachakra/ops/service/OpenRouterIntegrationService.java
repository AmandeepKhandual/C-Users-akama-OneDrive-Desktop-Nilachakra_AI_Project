package com.nilachakra.ops.service;

import com.nilachakra.ops.dto.OpenRouterIntegrationRequestDTO;
import com.nilachakra.ops.dto.OpenRouterIntegrationResponseDTO;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Map;

public interface OpenRouterIntegrationService {

    Mono<OpenRouterIntegrationResponseDTO> processQuery(OpenRouterIntegrationRequestDTO requestDTO);

    Map<String, Object> buildQueryPayload(OpenRouterIntegrationRequestDTO requestDTO);

    Flux<OpenRouterIntegrationResponseDTO> processStreamingQuery(OpenRouterIntegrationRequestDTO requestDTO);

    void stopStreaming(String streamId);

}

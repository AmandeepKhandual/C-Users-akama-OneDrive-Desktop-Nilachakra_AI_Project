package com.nilachakra.ops.serviceimpl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nilachakra.ops.config.OpenRouterProperties;
import com.nilachakra.ops.dto.OpenRouterIntegrationResponseDTO;
import com.nilachakra.ops.service.OpenRouterService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.Disposable;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Slf4j
public class OpenRouterServiceImpl implements OpenRouterService {

    private final WebClient webClient;
    private final OpenRouterProperties openRouterProperties;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private final Map<String, Sinks.Many<OpenRouterIntegrationResponseDTO>> streamSinkMap = new ConcurrentHashMap<>();
    private final Map<String, Disposable> activeStreams = new ConcurrentHashMap<>();

    public OpenRouterServiceImpl(WebClient.Builder builder, OpenRouterProperties openRouterProperties) {
        this.openRouterProperties = openRouterProperties;
        this.webClient = builder.baseUrl(openRouterProperties.getBaseUrl()).build();
    }

    @Override
    public <T> Mono<T> getModelResponse(Map<String, Object> request, Class<T> responseType) {
        log.debug("Sending request to OpenRouter model: {}", request.get("model"));

        return webClient.post()
                .uri(openRouterProperties.getUri())
                .header("Authorization", "Bearer " + openRouterProperties.getApiKey())
                .bodyValue(request)
                .retrieve()
                .bodyToMono(responseType)
                .doOnSuccess(resp -> log.info("Model response received successfully"))
                .doOnError(e -> log.error("Error from AI model API: {}", e.getMessage(), e));
    }

    @Override
    public Flux<OpenRouterIntegrationResponseDTO> streamQuery(Map<String, Object> payload, String streamId) {
        String modelName = Objects.toString(payload.get("model"), "unknown");
        log.info("Starting OpenRouter stream: streamId={}, model={}", streamId, modelName);

        Sinks.Many<OpenRouterIntegrationResponseDTO> sink = Sinks.many().multicast().onBackpressureBuffer();
        Flux<OpenRouterIntegrationResponseDTO> flux = sink.asFlux().publish().autoConnect();
        streamSinkMap.put(streamId, sink);

        Disposable disposable = webClient.post()
                .uri(openRouterProperties.getUri())
                .header("Authorization", "Bearer " + openRouterProperties.getApiKey())
                .header("Accept", "text/event-stream")
                .bodyValue(payload)
                .retrieve()
                .bodyToFlux(String.class)
                .map(String::trim)
                .filter(line -> !line.isEmpty())
                .takeUntil(line -> line.contains("[DONE]"))
                .flatMap(chunk -> {
                    var dto = extractDtoFromChunk(chunk, streamId);
                    return dto == null ? Mono.empty() : Mono.just(dto);
                })
                .filter(Objects::nonNull)
                .doOnNext(sink::tryEmitNext)
                .doOnError(e -> {
                    log.error("[{}] Streaming error: {}", streamId, e.getMessage(), e);
                    sink.tryEmitNext(OpenRouterIntegrationResponseDTO.builder()
                            .error(e.getMessage())
                            .streamId(streamId)
                            .build());
                    sink.tryEmitComplete();
                })
                .doOnComplete(() -> {
                    log.info("[{}] Streaming completed successfully", streamId);
                    sink.tryEmitNext(OpenRouterIntegrationResponseDTO.builder()
                            .answer("[DONE]")
                            .streamId(streamId)
                            .build());
                    sink.tryEmitComplete();
                    cleanupStream(streamId);
                })
                .subscribe();

        activeStreams.put(streamId, disposable);

        return flux.doFinally(signal -> log.debug("[{}] Stream closed with signal={}", streamId, signal));
    }

    @Override
    public void stopStream(String streamId) {
        Disposable disposable = activeStreams.remove(streamId);
        if (disposable != null && !disposable.isDisposed()) {
            disposable.dispose();
            streamSinkMap.remove(streamId);
            log.info("Stream manually stopped: streamId={}", streamId);
        } else {
            log.warn("Attempted to stop inactive/non-existent stream: streamId={}", streamId);
        }
    }

    private void cleanupStream(String streamId) {
        activeStreams.remove(streamId);
        streamSinkMap.remove(streamId);
        log.debug("Cleaned up stream resources for streamId={}", streamId);
    }

    private OpenRouterIntegrationResponseDTO extractDtoFromChunk(String jsonChunk, String streamId) {
        try {
            if ("[DONE]".equals(jsonChunk.trim())) {
                return OpenRouterIntegrationResponseDTO.builder()
                        .answer("[DONE]")
                        .streamId(streamId)
                        .build();
            }

            JsonNode node = objectMapper.readTree(jsonChunk);
            JsonNode contentNode = node.path("choices").get(0).path("delta").path("content");

            if (contentNode != null && !contentNode.isMissingNode()) {
                String content = contentNode.asText("");

                if (content.contains("<T")) {
                    return OpenRouterIntegrationResponseDTO.builder()
                            .answer("[DONE] <T")
                            .streamId(streamId)
                            .build();
                }

                if (!content.isBlank()) {
                    return OpenRouterIntegrationResponseDTO.builder()
                            .answer(content)
                            .streamId(streamId)
                            .build();
                }
            }
            JsonNode usageNode = node.path("usage");
            if (!usageNode.isMissingNode() && !usageNode.isEmpty()) {
                return OpenRouterIntegrationResponseDTO.builder()
                        .inputToken(usageNode.path("prompt_tokens").asLong(0))
                        .outPutToken(usageNode.path("completion_tokens").asLong(0))
                        .totalToken(usageNode.path("total_tokens").asLong(0))
                        .streamId(streamId)
                        .build();
            }

            return null;
        } catch (Exception e) {
            log.error("[{}] Failed to parse stream chunk: {}", streamId, e.getMessage(), e);
            return OpenRouterIntegrationResponseDTO.builder()
                    .error("Parse error: " + e.getMessage())
                    .streamId(streamId)
                    .build();
        }
    }


}

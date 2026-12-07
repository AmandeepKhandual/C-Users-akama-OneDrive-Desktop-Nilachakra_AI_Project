package com.nilachakra.ops.controller;

import com.nilachakra.ops.dto.OpenRouterIntegrationRequestDTO;
import com.nilachakra.ops.dto.OpenRouterIntegrationResponseDTO;
import com.nilachakra.ops.service.OpenRouterIntegrationService;
import com.nilachakra.ops.util.GlobalResponseHandler;
import com.nilachakra.ops.util.TraceUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/ai/queries")
public class OpenRouterIntegrationController {

    private final OpenRouterIntegrationService openRouterIntegrationService;

    // ---------------- Normal Query ----------------
    @PostMapping()
    public Mono<ResponseEntity<GlobalResponseHandler<OpenRouterIntegrationResponseDTO>>> processQuery(
            @RequestBody OpenRouterIntegrationRequestDTO requestDTO) {

        String traceId = TraceUtil.generateTraceId();
        log.info("[{}] Received query request", traceId);

        return openRouterIntegrationService.processQuery(requestDTO)
                .map(result -> {
                    log.info("[{}] Successfully processed query", traceId);
                    GlobalResponseHandler<OpenRouterIntegrationResponseDTO> response =
                            GlobalResponseHandler.success(result, "Query processed successfully", HttpStatus.OK.value(), traceId);
                    return ResponseEntity.ok(response);
                });
    }

    // ---------------- Streaming Query ----------------
    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<OpenRouterIntegrationResponseDTO> processStreamingQuery(
            @RequestBody OpenRouterIntegrationRequestDTO requestDTO) {

        String traceId = TraceUtil.generateTraceId();
        log.info("[{}] Starting streaming query", traceId);

        return openRouterIntegrationService.processStreamingQuery(requestDTO)
                .doOnSubscribe(sub -> log.debug("[{}] Stream started", traceId))
                .doOnNext(chunk -> log.trace("[{}] Stream chunk received: {}", traceId, chunk))
                .doOnComplete(() -> log.info("[{}] Stream completed", traceId))
                .doFinally(signal -> log.debug("[{}] Stream closed with signal={}", traceId, signal));
    }

    @PostMapping("/stop/{streamId}")
    public Mono<ResponseEntity<GlobalResponseHandler<String>>> stopStream(@PathVariable String streamId) {

        String traceId = TraceUtil.generateTraceId();
        log.info("[{}] Request to stop streamId={}", traceId, streamId);

        return Mono.fromRunnable(() -> openRouterIntegrationService.stopStreaming(streamId))
                .subscribeOn(Schedulers.boundedElastic())
                .then(
                        Mono.fromSupplier(() -> {
                            GlobalResponseHandler<String> response =
                                    GlobalResponseHandler.success("Stream stopped successfully",
                                            "Stream stopped successfully",
                                            HttpStatus.OK.value(),
                                            traceId);
                            return ResponseEntity.ok(response);
                        })
                );
    }
}

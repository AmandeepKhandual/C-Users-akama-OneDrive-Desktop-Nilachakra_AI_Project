package com.nilachakra.ops.exception;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nilachakra.ops.util.GlobalResponseHandler;
import com.nilachakra.ops.util.TraceUtil;
import feign.FeignException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

import java.sql.SQLException;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ElementNotFoundException.class)
    public Mono<ResponseEntity<GlobalResponseHandler<Object>>> handleNotFound(ElementNotFoundException ex) {
        String traceId = TraceUtil.generateTraceId();
        log.warn("[{}] ElementNotFoundException: {}", traceId, ex.getMessage(), ex);
        return Mono.just(ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(GlobalResponseHandler.error(ex.getMessage(),
                        HttpStatus.NOT_FOUND.value(),
                        traceId))
        );
    }

    @ExceptionHandler(BadRequestException.class)
    public Mono<ResponseEntity<GlobalResponseHandler<Object>>> handleBadRequest(BadRequestException ex) {
        String traceId = TraceUtil.generateTraceId();
        log.warn("[{}] BadRequestException: {}", traceId, ex.getMessage(), ex);
        return Mono.just(ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(GlobalResponseHandler.error(ex.getMessage(),
                        HttpStatus.BAD_REQUEST.value(),
                        traceId))
        );
    }

    @ExceptionHandler(WebExchangeBindException.class)
    public Mono<ResponseEntity<GlobalResponseHandler<Object>>> handleValidation(WebExchangeBindException ex) {
        String traceId = TraceUtil.generateTraceId();
        String message = ex.getAllErrors().stream()
                .map(error -> error.getDefaultMessage())
                .collect(Collectors.joining(", "));
        log.warn("[{}] Validation error: {}", traceId, message, ex);
        return Mono.just(ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(GlobalResponseHandler.error(message,
                        HttpStatus.BAD_REQUEST.value(),
                        traceId))
        );
    }

    @ExceptionHandler(SQLException.class)
    public Mono<ResponseEntity<GlobalResponseHandler<Object>>> handleDatabase(SQLException ex) {
        String traceId = TraceUtil.generateTraceId();
        log.error("[{}] Database error: {}", traceId, ex.getMessage(), ex);
        return Mono.just(ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(GlobalResponseHandler.error("Database error: " + ex.getMessage(),
                        HttpStatus.INTERNAL_SERVER_ERROR.value(),
                        traceId))
        );
    }

    @ExceptionHandler(FeignException.class)
    public Mono<ResponseEntity<GlobalResponseHandler<Object>>> handleFeignException(FeignException ex) {
        String traceId = TraceUtil.generateTraceId();
        int status = ex.status();
        String message;

        try {
            String content = ex.contentUTF8();
            if (content != null && !content.isBlank()) {
                ObjectMapper mapper = new ObjectMapper();
                JsonNode node = mapper.readTree(content);
                message = node.has("message") ? node.get("message").asText() : content;
            } else {
                message = ex.getMessage();
            }
        } catch (Exception e) {
            message = ex.getMessage();
        }

        log.error("[{}] FeignException (status={}): {}", traceId, status, message, ex);

        return Mono.just(ResponseEntity
                .status(status > 0 ? status : HttpStatus.INTERNAL_SERVER_ERROR.value())
                .body(GlobalResponseHandler.error(
                        message,
                        status > 0 ? status : HttpStatus.INTERNAL_SERVER_ERROR.value(),
                        traceId))
        );
    }

    @ExceptionHandler(ResponseStatusException.class)
    public Mono<ResponseEntity<GlobalResponseHandler<Object>>> handleResponseStatus(ResponseStatusException ex) {
        String traceId = TraceUtil.generateTraceId();
        log.error("[{}] ResponseStatusException: {}", traceId, ex.getReason(), ex);
        return Mono.just(ResponseEntity
                .status(ex.getStatusCode())
                .body(GlobalResponseHandler.error(ex.getReason(),
                        ex.getStatusCode().value(),
                        traceId))
        );
    }

    @ExceptionHandler(Exception.class)
    public Mono<ResponseEntity<GlobalResponseHandler<Object>>> handleGeneric(Exception ex) {
        String traceId = TraceUtil.generateTraceId();
        log.error("[{}] Unexpected error occurred: {}", traceId, ex.getMessage(), ex);
        return Mono.just(ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(GlobalResponseHandler.error("Unexpected error: " + ex.getMessage(),
                        HttpStatus.INTERNAL_SERVER_ERROR.value(),
                        traceId))
        );
    }
}

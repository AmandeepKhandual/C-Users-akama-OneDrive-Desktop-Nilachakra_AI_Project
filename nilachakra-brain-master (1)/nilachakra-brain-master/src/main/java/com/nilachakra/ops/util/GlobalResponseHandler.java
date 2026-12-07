package com.nilachakra.ops.util;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class GlobalResponseHandler<T> {
    private String message;
    private Integer statusCode;
    private T data;
    private LocalDateTime timestamp;
    private String traceId; // Add traceId for logging/correlation

    // Factory method for success response
    public static <T> GlobalResponseHandler<T> success(T data, String message, Integer statusCode, String traceId) {
        return GlobalResponseHandler.<T>builder()
                .data(data)
                .message(message)
                .statusCode(statusCode)
                .traceId(traceId)
                .timestamp(LocalDateTime.now())
                .build();
    }

    // Factory method for error response
    public static <T> GlobalResponseHandler<T> error(String message, Integer statusCode, String traceId) {
        return GlobalResponseHandler.<T>builder()
                .data(null)
                .message(message)
                .statusCode(statusCode)
                .traceId(traceId)
                .timestamp(LocalDateTime.now())
                .build();
    }
}

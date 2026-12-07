package com.nilachakra.ops.util;

import org.springframework.stereotype.Component;

import java.util.UUID;
@Component
public class TraceUtil {
    public static String generateTraceId() {
        return UUID.randomUUID().toString();
    }
}

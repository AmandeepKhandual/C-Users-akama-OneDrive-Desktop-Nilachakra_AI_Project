package com.nilachakra.ops.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import reactor.core.publisher.Mono;

@Component
public class KeepAliveScheduler {

    private static final Logger log = LoggerFactory.getLogger(KeepAliveScheduler.class);

    @Value("${app.self-health-url}")
    private String healthUrl;

    @Scheduled(fixedRateString = "${app.keepalive.interval}")
    public void pingSelf() {
        WebClient.create()
                .get()
                .uri(healthUrl)
                .retrieve()
                .bodyToMono(String.class)
                .doOnSuccess(response -> log.info("✅ Keep-alive ping successful: {}", healthUrl))
                .doOnError(error -> log.error("❌ Keep-alive ping failed: {}", error.getMessage()))
                .onErrorResume(error -> Mono.empty())
                .subscribe();
    }
}

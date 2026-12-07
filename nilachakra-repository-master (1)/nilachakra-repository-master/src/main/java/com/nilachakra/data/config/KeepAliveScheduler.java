package com.nilachakra.data.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Component
public class KeepAliveScheduler {

    private static final Logger log = LoggerFactory.getLogger(KeepAliveScheduler.class);

    @Value("${app.self-health-url}")
    private String healthUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    @Scheduled(fixedRateString = "${app.keepalive.interval}")
    public void pingSelf() {
        try {
            String response = restTemplate.getForObject(healthUrl, String.class);
            log.info("✅ Keep-alive ping successful to [{}] ", healthUrl);
        } catch (RestClientException ex) {
            log.error("❌ Keep-alive ping failed to [{}] ", healthUrl);
        } catch (Exception e) {
            log.error("❌ Unexpected error during keep-alive ping to [{}]", healthUrl, e);
        }
    }
}


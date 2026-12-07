package com.nilachakra.ops;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.server.WebFilter;

@SpringBootApplication
@EnableFeignClients(basePackages = "com.nilachakra.ops")
@EnableScheduling
public class NilachakraBrainApplication {

    public static void main(String[] args) {
        SpringApplication.run(NilachakraBrainApplication.class, args);
    }

    @Bean
    public WebFilter contextPathFilter() {
        return (exchange, chain) -> {
            exchange.getAttributes().put("org.springframework.web.server.WebExchange.contextPath", "/brain");
            return chain.filter(exchange);
        };
    }
}

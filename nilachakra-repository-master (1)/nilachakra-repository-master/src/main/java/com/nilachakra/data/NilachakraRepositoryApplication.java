package com.nilachakra.data;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableJpaAuditing
@EnableFeignClients(basePackages = "com.nilachakra.data")
@EnableScheduling
public class NilachakraRepositoryApplication {

	public static void main(String[] args) {
		SpringApplication.run(NilachakraRepositoryApplication.class, args);
	}

}

package com.ci.medhead.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {
    @Bean
    public WebClient googleWebClient() {
        return WebClient.builder()
            .baseUrl("https://maps.googleapis.com/maps/api")
            .build();
    }
}

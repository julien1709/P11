package com.ci.medhead.service;

import java.time.Duration;
import com.ci.medhead.model.dto.DistanceMatrixResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class GoogleDistanceService {

    private final WebClient googleWebClient;

    @Value("${google.api.key}")
    private String googleApiKey;

    public GoogleDistanceService(WebClient googleWebClient) {
        this.googleWebClient = googleWebClient;
    }

    @Cacheable(value = "roadDistances", key = "#origins + '->' + #destinations")
    public DistanceMatrixResponse fetchGoogleDistances(String origins, String destinations) {
        return googleWebClient.get()
            .uri(uriBuilder -> uriBuilder
                .path("/distancematrix/json")
                .queryParam("origins", origins)
                .queryParam("destinations", destinations)
                .queryParam("key", googleApiKey)
                .build())
            .accept(MediaType.APPLICATION_JSON)
            .retrieve()
            .bodyToMono(DistanceMatrixResponse.class)
            .timeout(Duration.ofSeconds(2))
            .block();
    }
}

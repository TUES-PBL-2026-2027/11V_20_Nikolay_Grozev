package com.example.catalog_notification_service.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@Configuration
public class AuthClientConfig {

    private static final String API_KEY_HEADER = "X-Internal-Api-Key";
    private static final Duration TIMEOUT = Duration.ofSeconds(2);

    // One HTTP client for every call to the auth service's /internal endpoints.
    @Bean
    RestClient authRestClient(@Value("${auth-service.url}") String authServiceUrl,
                              @Value("${internal.api-key}") String apiKey) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(TIMEOUT);
        requestFactory.setReadTimeout(TIMEOUT);
        return RestClient.builder()
                .baseUrl(authServiceUrl)
                .defaultHeader(API_KEY_HEADER, apiKey)
                .requestFactory(requestFactory)
                .build();
    }
}

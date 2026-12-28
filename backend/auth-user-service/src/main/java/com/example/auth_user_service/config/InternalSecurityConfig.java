package com.example.auth_user_service.config;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@Configuration
public class InternalSecurityConfig {

    private static final String API_KEY_HEADER = "X-Internal-Api-Key";

    private final byte[] apiKey;

    public InternalSecurityConfig(@Value("${internal.api-key}") String apiKey) {
        this.apiKey = apiKey.getBytes(StandardCharsets.UTF_8);
    }

    @Bean
    @Order(1)
    SecurityFilterChain internalFilterChain(HttpSecurity http) throws Exception {
        return http
                .securityMatcher("/internal/**")
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(requests -> requests
                        .anyRequest().access((authentication, context) ->
                                new AuthorizationDecision(hasValidApiKey(context.getRequest()))))
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .build();
    }

    private boolean hasValidApiKey(HttpServletRequest request) {
        String provided = request.getHeader(API_KEY_HEADER);
        // isEqual takes the same time for any guess, so the key cannot be found by timing.
        return provided != null && MessageDigest.isEqual(provided.getBytes(StandardCharsets.UTF_8), apiKey);
    }
}

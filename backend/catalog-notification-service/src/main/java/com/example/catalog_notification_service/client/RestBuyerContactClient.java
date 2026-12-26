package com.example.catalog_notification_service.client;

import com.example.catalog_notification_service.dto.ContactsRequest;
import com.example.catalog_notification_service.dto.UserContactResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Duration;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class RestBuyerContactClient implements BuyerContactClient {

    private static final Logger log = LoggerFactory.getLogger(RestBuyerContactClient.class);
    private static final String API_KEY_HEADER = "X-Internal-Api-Key";
    private static final Duration TIMEOUT = Duration.ofSeconds(2);

    private final RestClient restClient;

    public RestBuyerContactClient(@Value("${auth-service.url}") String authServiceUrl,
                                  @Value("${internal.api-key}") String apiKey) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(TIMEOUT);
        requestFactory.setReadTimeout(TIMEOUT);
        this.restClient = RestClient.builder()
                .baseUrl(authServiceUrl)
                .defaultHeader(API_KEY_HEADER, apiKey)
                .requestFactory(requestFactory)
                .build();
    }

    @Override
    public Optional<UserContactResponse> findContact(UUID userId) {
        try {
            return Optional.ofNullable(restClient.get()
                    .uri("/internal/users/{userId}/contact", userId)
                    .retrieve()
                    .body(UserContactResponse.class));
        } catch (RestClientException exception) {
            // A listing must stay viewable while the auth service is down.
            log.error("Could not get the contact of user {}", userId, exception);
            return Optional.empty();
        }
    }

    @Override
    public Map<UUID, UserContactResponse> findContacts(Collection<UUID> userIds) {
        if (userIds.isEmpty()) {
            return Map.of();
        }
        try {
            List<UserContactResponse> contacts = restClient.post()
                    .uri("/internal/users/contacts")
                    .body(new ContactsRequest(List.copyOf(userIds)))
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {
                    });
            return contacts.stream()
                    .collect(Collectors.toMap(UserContactResponse::userId, Function.identity()));
        } catch (RestClientException exception) {
            log.error("Could not get the contacts of {} users", userIds.size(), exception);
            return Map.of();
        }
    }
}

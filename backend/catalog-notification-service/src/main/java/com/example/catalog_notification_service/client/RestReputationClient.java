package com.example.catalog_notification_service.client;

import com.example.catalog_notification_service.dto.ReputationUpdateRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.UUID;

@Component
public class RestReputationClient implements ReputationClient {

    private static final Logger log = LoggerFactory.getLogger(RestReputationClient.class);

    private final RestClient restClient;

    public RestReputationClient(RestClient authRestClient) {
        this.restClient = authRestClient;
    }

    @Override
    public void updateReputation(UUID userId, int reputationScore) {
        try {
            restClient.put()
                    .uri("/internal/users/{userId}/reputation", userId)
                    .body(new ReputationUpdateRequest(reputationScore))
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException exception) {
            log.error("Could not update the reputation of user {}", userId, exception);
        }
    }
}

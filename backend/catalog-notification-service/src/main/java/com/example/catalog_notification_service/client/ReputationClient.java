package com.example.catalog_notification_service.client;

import java.util.UUID;

public interface ReputationClient {

    /** Never throws: the review is already saved, and the next one sends the correct total again. */
    void updateReputation(UUID userId, int reputationScore);
}

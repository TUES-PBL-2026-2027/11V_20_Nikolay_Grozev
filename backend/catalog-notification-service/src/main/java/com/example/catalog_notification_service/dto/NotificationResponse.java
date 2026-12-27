package com.example.catalog_notification_service.dto;

import java.time.Instant;
import java.util.UUID;

// contact and reputationScore are null when contactAvailable is false.
public record NotificationResponse(
        UUID id,
        UUID listingId,
        String listingTitle,
        UUID buyerId,
        boolean read,
        Instant createdAt,
        ContactAction contact,
        boolean contactAvailable,
        Integer reputationScore) {
}

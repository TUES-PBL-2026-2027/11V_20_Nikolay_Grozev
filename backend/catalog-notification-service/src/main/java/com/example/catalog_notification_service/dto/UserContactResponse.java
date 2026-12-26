package com.example.catalog_notification_service.dto;

import java.util.UUID;

// What the auth service returns. It holds private data, so it is never sent to the frontend as it is.
public record UserContactResponse(
        UUID userId,
        String fullName,
        String email,
        String phone,
        PreferredChannel preferredChannel,
        int reputationScore) {
}

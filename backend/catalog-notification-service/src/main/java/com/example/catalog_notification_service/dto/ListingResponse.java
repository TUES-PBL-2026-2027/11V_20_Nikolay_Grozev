package com.example.catalog_notification_service.dto;

import com.example.catalog_notification_service.entity.ListingStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ListingResponse(
        UUID id,
        UUID sellerId,
        String title,
        String description,
        BigDecimal price,
        String meetingLocation,
        Instant meetingDate,
        ListingStatus status,
        Instant createdAt) {
}

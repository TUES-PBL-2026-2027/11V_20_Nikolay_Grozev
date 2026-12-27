package com.example.catalog_notification_service.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record MarkSoldRequest(@NotNull UUID buyerId) {
}

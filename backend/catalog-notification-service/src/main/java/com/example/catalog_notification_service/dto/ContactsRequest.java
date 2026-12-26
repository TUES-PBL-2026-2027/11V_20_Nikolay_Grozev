package com.example.catalog_notification_service.dto;

import java.util.List;
import java.util.UUID;

public record ContactsRequest(List<UUID> userIds) {
}

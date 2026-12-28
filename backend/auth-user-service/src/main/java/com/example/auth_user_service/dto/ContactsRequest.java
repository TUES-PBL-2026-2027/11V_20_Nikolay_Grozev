package com.example.auth_user_service.dto;

import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

public record ContactsRequest(@NotNull List<@NotNull UUID> userIds) {
}

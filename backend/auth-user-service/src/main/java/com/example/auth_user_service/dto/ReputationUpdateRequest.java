package com.example.auth_user_service.dto;

import jakarta.validation.constraints.NotNull;

// Integer, not int: a missing value must be rejected instead of silently becoming 0.
public record ReputationUpdateRequest(@NotNull Integer reputationScore) {
}

package com.example.catalog_notification_service.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

// No reviewer or target here: the server takes both from the token and the deal.
public record CreateReviewRequest(
        @NotNull UUID listingId,
        @NotNull Integer score,
        @Size(max = 500) String comment) {

    // A missing score is left to @NotNull, so it is reported only once.
    @AssertTrue(message = "score must be 1 or -1")
    public boolean isScoreAllowed() {
        return score == null || score == 1 || score == -1;
    }
}

package com.example.catalog_notification_service.dto;

import com.example.catalog_notification_service.entity.ReputationReview;

import java.time.Instant;
import java.util.UUID;

public record ReviewResponse(
        UUID id,
        UUID listingId,
        UUID reviewerId,
        UUID targetUserId,
        int score,
        String comment,
        Instant createdAt) {

    public static ReviewResponse from(ReputationReview review) {
        return new ReviewResponse(review.getId(), review.getListingId(), review.getReviewerId(),
                review.getTargetUserId(), review.getScore(), review.getComment(), review.getCreatedAt());
    }
}

package com.example.catalog_notification_service.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "reputation_reviews")
public class ReputationReview {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private UUID listingId;

    private UUID reviewerId;

    private UUID targetUserId;

    private int score;

    private String comment;

    private Instant createdAt;

    protected ReputationReview() {
    }

    public ReputationReview(UUID listingId, UUID reviewerId, UUID targetUserId, int score, String comment) {
        this.listingId = listingId;
        this.reviewerId = reviewerId;
        this.targetUserId = targetUserId;
        this.score = score;
        this.comment = comment;
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getListingId() {
        return listingId;
    }

    public UUID getReviewerId() {
        return reviewerId;
    }

    public UUID getTargetUserId() {
        return targetUserId;
    }

    public int getScore() {
        return score;
    }

    public String getComment() {
        return comment;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}

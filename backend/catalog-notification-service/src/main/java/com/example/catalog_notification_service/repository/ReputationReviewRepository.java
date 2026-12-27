package com.example.catalog_notification_service.repository;

import com.example.catalog_notification_service.entity.ReputationReview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Set;
import java.util.UUID;

public interface ReputationReviewRepository extends JpaRepository<ReputationReview, UUID> {

    @Query("select review.listingId from ReputationReview review where review.reviewerId = :reviewerId")
    Set<UUID> findListingIdsReviewedBy(UUID reviewerId);
}

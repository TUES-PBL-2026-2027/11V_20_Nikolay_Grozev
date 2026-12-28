package com.example.catalog_notification_service.repository;

import com.example.catalog_notification_service.entity.ReputationReview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public interface ReputationReviewRepository extends JpaRepository<ReputationReview, UUID> {

    @Query("select review.listingId from ReputationReview review where review.reviewerId = :reviewerId")
    Set<UUID> findListingIdsReviewedBy(UUID reviewerId);

    List<ReputationReview> findByTargetUserIdOrderByCreatedAtDesc(UUID targetUserId);

    // The only place where a reputation score is calculated.
    @Query("select coalesce(sum(review.score), 0) from ReputationReview review where review.targetUserId = :userId")
    long sumScores(UUID userId);
}

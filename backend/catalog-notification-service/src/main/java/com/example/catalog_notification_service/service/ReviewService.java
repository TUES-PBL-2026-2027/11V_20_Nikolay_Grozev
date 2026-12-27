package com.example.catalog_notification_service.service;

import com.example.catalog_notification_service.client.ReputationClient;
import com.example.catalog_notification_service.dto.CreateReviewRequest;
import com.example.catalog_notification_service.dto.ReviewResponse;
import com.example.catalog_notification_service.entity.Listing;
import com.example.catalog_notification_service.entity.ListingStatus;
import com.example.catalog_notification_service.entity.ReputationReview;
import com.example.catalog_notification_service.exception.AlreadyReviewedException;
import com.example.catalog_notification_service.exception.ListingNotFoundException;
import com.example.catalog_notification_service.exception.ListingNotSoldException;
import com.example.catalog_notification_service.exception.NotDealParticipantException;
import com.example.catalog_notification_service.repository.ListingRepository;
import com.example.catalog_notification_service.repository.ReputationReviewRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ReviewService {

    private final ListingRepository listingRepository;
    private final ReputationReviewRepository reviewRepository;
    private final ReputationClient reputationClient;

    public ReviewService(ListingRepository listingRepository, ReputationReviewRepository reviewRepository,
                         ReputationClient reputationClient) {
        this.listingRepository = listingRepository;
        this.reviewRepository = reviewRepository;
        this.reputationClient = reputationClient;
    }

    // Deliberately not @Transactional: save() commits on its own, before the auth service is called.
    public ReviewResponse createReview(UUID reviewerId, CreateReviewRequest request) {
        Listing listing = listingRepository.findById(request.listingId())
                .orElseThrow(ListingNotFoundException::new);
        if (listing.getStatus() != ListingStatus.SOLD) {
            throw new ListingNotSoldException();
        }
        ReputationReview review = save(new ReputationReview(listing.getId(), reviewerId,
                otherParty(listing, reviewerId), request.score(), request.comment()));
        sendNewScore(review.getTargetUserId());
        return ReviewResponse.from(review);
    }

    public List<ReviewResponse> getReviews(UUID userId) {
        return reviewRepository.findByTargetUserIdOrderByCreatedAtDesc(userId).stream()
                .map(ReviewResponse::from)
                .toList();
    }

    private UUID otherParty(Listing listing, UUID reviewerId) {
        if (reviewerId.equals(listing.getSellerId())) {
            return listing.getBuyerId();
        }
        if (reviewerId.equals(listing.getBuyerId())) {
            return listing.getSellerId();
        }
        throw new NotDealParticipantException();
    }

    private ReputationReview save(ReputationReview review) {
        try {
            return reviewRepository.save(review);
        } catch (DataIntegrityViolationException exception) {
            // The unique constraint also stops two simultaneous requests, which a check before saving would not.
            throw new AlreadyReviewedException();
        }
    }

    private void sendNewScore(UUID userId) {
        reputationClient.updateReputation(userId, Math.toIntExact(reviewRepository.sumScores(userId)));
    }
}

package com.example.catalog_notification_service.service;

import com.example.catalog_notification_service.client.ReputationClient;
import com.example.catalog_notification_service.dto.CreateReviewRequest;
import com.example.catalog_notification_service.dto.ReviewResponse;
import com.example.catalog_notification_service.entity.Listing;
import com.example.catalog_notification_service.entity.ReputationReview;
import com.example.catalog_notification_service.exception.AlreadyReviewedException;
import com.example.catalog_notification_service.exception.ListingNotFoundException;
import com.example.catalog_notification_service.exception.ListingNotSoldException;
import com.example.catalog_notification_service.exception.NotDealParticipantException;
import com.example.catalog_notification_service.repository.ListingRepository;
import com.example.catalog_notification_service.repository.ReputationReviewRepository;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    private final UUID listingId = UUID.randomUUID();
    private final UUID sellerId = UUID.randomUUID();
    private final UUID buyerId = UUID.randomUUID();
    private final Listing listing = new Listing(sellerId, "Bike", "Red bike", BigDecimal.TEN, null, null);
    private final CreateReviewRequest request = new CreateReviewRequest(listingId, 1, "Great");

    @Mock
    private ListingRepository listingRepository;
    @Mock
    private ReputationReviewRepository reviewRepository;
    @Mock
    private ReputationClient reputationClient;
    @InjectMocks
    private ReviewService reviewService;

    @Test
    void buyerReviewsSellerAndNewScoreIsSent() {
        givenSoldListing();
        givenSaveSucceeds();
        when(reviewRepository.sumScores(sellerId)).thenReturn(3L);

        ReviewResponse response = reviewService.createReview(buyerId, request);

        assertEquals(sellerId, response.targetUserId());
        assertEquals(buyerId, response.reviewerId());
        verify(reputationClient).updateReputation(sellerId, 3);
    }

    @Test
    void sellerReviewsBuyer() {
        givenSoldListing();
        givenSaveSucceeds();

        ReviewResponse response = reviewService.createReview(sellerId, request);

        assertEquals(buyerId, response.targetUserId());
    }

    @Test
    void missingListingIsRejected() {
        when(listingRepository.findById(listingId)).thenReturn(Optional.empty());

        assertThrows(ListingNotFoundException.class, () -> reviewService.createReview(buyerId, request));
    }

    @Test
    void unsoldListingCannotBeReviewed() {
        when(listingRepository.findById(listingId)).thenReturn(Optional.of(listing));

        assertThrows(ListingNotSoldException.class, () -> reviewService.createReview(sellerId, request));
    }

    @Test
    void strangerCannotReview() {
        givenSoldListing();

        assertThrows(NotDealParticipantException.class,
                () -> reviewService.createReview(UUID.randomUUID(), request));
        verifyNoInteractions(reputationClient);
    }

    @Test
    void secondReviewIsRejected() {
        givenSoldListing();
        when(reviewRepository.save(any())).thenThrow(new DataIntegrityViolationException("duplicate"));

        assertThrows(AlreadyReviewedException.class, () -> reviewService.createReview(buyerId, request));
        verifyNoInteractions(reputationClient);
    }

    @Test
    void reviewsReceivedByUserAreReturned() {
        when(reviewRepository.findByTargetUserIdOrderByCreatedAtDesc(sellerId))
                .thenReturn(List.of(new ReputationReview(listingId, buyerId, sellerId, -1, null)));

        assertEquals(-1, reviewService.getReviews(sellerId).getFirst().score());
    }

    @Test
    void onlyPlusOrMinusOneIsAValidScore() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            Validator validator = factory.getValidator();

            assertEquals(0, violations(validator, 1));
            assertEquals(0, violations(validator, -1));
            assertEquals(1, violations(validator, 0));
            assertEquals(1, violations(validator, 2));
            assertEquals(1, violations(validator, null));
        }
    }

    private int violations(Validator validator, Integer score) {
        return validator.validate(new CreateReviewRequest(listingId, score, null)).size();
    }

    private void givenSoldListing() {
        listing.markSoldTo(buyerId);
        when(listingRepository.findById(listingId)).thenReturn(Optional.of(listing));
    }

    private void givenSaveSucceeds() {
        when(reviewRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
    }
}

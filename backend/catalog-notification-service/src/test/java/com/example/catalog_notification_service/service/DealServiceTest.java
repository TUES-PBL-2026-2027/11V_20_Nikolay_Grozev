package com.example.catalog_notification_service.service;

import com.example.catalog_notification_service.dto.DealResponse;
import com.example.catalog_notification_service.dto.ListingResponse;
import com.example.catalog_notification_service.entity.Listing;
import com.example.catalog_notification_service.entity.ListingStatus;
import com.example.catalog_notification_service.exception.BuyerNotInterestedException;
import com.example.catalog_notification_service.exception.ListingNotFoundException;
import com.example.catalog_notification_service.exception.ListingSoldException;
import com.example.catalog_notification_service.exception.NotSellerException;
import com.example.catalog_notification_service.repository.ListingRepository;
import com.example.catalog_notification_service.repository.NotificationRepository;
import com.example.catalog_notification_service.repository.ReputationReviewRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DealServiceTest {

    private final UUID listingId = UUID.randomUUID();
    private final UUID sellerId = UUID.randomUUID();
    private final UUID buyerId = UUID.randomUUID();
    private final Listing listing = new Listing(sellerId, "Bike", "Red bike", BigDecimal.TEN, null, null);

    @Mock
    private ListingRepository listingRepository;
    @Mock
    private NotificationRepository notificationRepository;
    @Mock
    private ReputationReviewRepository reviewRepository;
    @InjectMocks
    private DealService dealService;

    @Test
    void sellerMarksListingSoldToInterestedBuyer() {
        givenListingExists();
        givenBuyerIsInterested(true);

        ListingResponse response = dealService.markSold(listingId, sellerId, buyerId);

        assertEquals(ListingStatus.SOLD, response.status());
        assertEquals(buyerId, listing.getBuyerId());
    }

    @Test
    void missingListingIsRejected() {
        when(listingRepository.findForUpdateById(listingId)).thenReturn(Optional.empty());

        assertThrows(ListingNotFoundException.class,
                () -> dealService.markSold(listingId, sellerId, buyerId));
    }

    @Test
    void onlySellerCanMarkSold() {
        givenListingExists();

        assertThrows(NotSellerException.class,
                () -> dealService.markSold(listingId, buyerId, buyerId));
        assertEquals(ListingStatus.ACTIVE, listing.getStatus());
    }

    @Test
    void buyerWithoutInterestIsRejected() {
        givenListingExists();
        givenBuyerIsInterested(false);

        assertThrows(BuyerNotInterestedException.class,
                () -> dealService.markSold(listingId, sellerId, buyerId));
        assertEquals(ListingStatus.ACTIVE, listing.getStatus());
    }

    @Test
    void listingCannotBeSoldTwice() {
        givenListingExists();
        listing.markSoldTo(buyerId);

        assertThrows(ListingSoldException.class,
                () -> dealService.markSold(listingId, sellerId, UUID.randomUUID()));
        assertEquals(buyerId, listing.getBuyerId());
    }

    @Test
    void dealsShowWhetherUserAlreadyReviewed() {
        givenSoldDeal(Set.of());

        List<DealResponse> deals = dealService.getDeals(sellerId);

        assertEquals("Bike", deals.getFirst().listing().title());
        assertFalse(deals.getFirst().reviewed());
    }

    @Test
    void reviewedDealIsFlagged() {
        givenSoldDeal(Set.of(listingId));

        assertTrue(dealService.getDeals(sellerId).getFirst().reviewed());
    }

    // The database assigns the id, so a test has to set it by hand.
    private void givenSoldDeal(Set<UUID> reviewedListingIds) {
        ReflectionTestUtils.setField(listing, "id", listingId);
        when(listingRepository.findDeals(sellerId, ListingStatus.SOLD)).thenReturn(List.of(listing));
        when(reviewRepository.findListingIdsReviewedBy(sellerId)).thenReturn(reviewedListingIds);
    }

    private void givenListingExists() {
        when(listingRepository.findForUpdateById(listingId)).thenReturn(Optional.of(listing));
    }

    private void givenBuyerIsInterested(boolean interested) {
        when(notificationRepository.existsByListingIdAndBuyerId(listingId, buyerId)).thenReturn(interested);
    }
}

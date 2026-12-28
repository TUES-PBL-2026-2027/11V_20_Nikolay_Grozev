package com.example.catalog_notification_service.service;

import com.example.catalog_notification_service.client.BuyerContactClient;
import com.example.catalog_notification_service.dto.CreateListingRequest;
import com.example.catalog_notification_service.dto.ListingDetailsResponse;
import com.example.catalog_notification_service.dto.ListingResponse;
import com.example.catalog_notification_service.dto.PreferredChannel;
import com.example.catalog_notification_service.dto.UserContactResponse;
import com.example.catalog_notification_service.entity.Listing;
import com.example.catalog_notification_service.entity.ListingStatus;
import com.example.catalog_notification_service.exception.ListingNotFoundException;
import com.example.catalog_notification_service.repository.ListingRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ListingServiceTest {

    private final UUID listingId = UUID.randomUUID();
    private final UUID sellerId = UUID.randomUUID();
    private final Listing listing = new Listing(sellerId, "Bike", "Red bike", BigDecimal.TEN, null, null);
    private final UserContactResponse seller = new UserContactResponse(sellerId, "Ivan Petrov",
            "ivan@example.com", null, PreferredChannel.EMAIL, 4);

    @Mock
    private ListingRepository listingRepository;
    @Mock
    private BuyerContactClient contactClient;
    @InjectMocks
    private ListingService listingService;

    @Test
    void activeListingsShowSellerNameAndReputation() {
        givenActiveListing();
        when(contactClient.findContacts(Set.of(sellerId))).thenReturn(Map.of(sellerId, seller));

        ListingDetailsResponse details = listingService.getActiveListings().getFirst();

        assertEquals("Ivan Petrov", details.sellerName());
        assertEquals(4, details.sellerReputationScore());
    }

    @Test
    void listingsAreShownWhenSellerIsUnavailable() {
        givenActiveListing();
        when(contactClient.findContacts(Set.of(sellerId))).thenReturn(Map.of());

        ListingDetailsResponse details = listingService.getActiveListings().getFirst();

        assertEquals("Bike", details.listing().title());
        assertNull(details.sellerName());
        assertNull(details.sellerReputationScore());
    }

    @Test
    void listingDetailsShowSeller() {
        when(listingRepository.findById(listingId)).thenReturn(Optional.of(listing));
        when(contactClient.findContact(sellerId)).thenReturn(Optional.of(seller));

        assertEquals("Ivan Petrov", listingService.getListing(listingId).sellerName());
    }

    @Test
    void missingListingIsRejected() {
        when(listingRepository.findById(listingId)).thenReturn(Optional.empty());

        assertThrows(ListingNotFoundException.class, () -> listingService.getListing(listingId));
    }

    @Test
    void newListingIsActiveAndBelongsToSeller() {
        when(listingRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        ListingResponse response = listingService.createListing(sellerId,
                new CreateListingRequest("Bike", "Red bike", BigDecimal.TEN, "Center", null));

        assertEquals(sellerId, response.sellerId());
        assertEquals("Center", response.meetingLocation());
        assertEquals(ListingStatus.ACTIVE, response.status());
    }

    private void givenActiveListing() {
        when(listingRepository.findByStatusOrderByCreatedAtDesc(ListingStatus.ACTIVE))
                .thenReturn(List.of(listing));
    }
}

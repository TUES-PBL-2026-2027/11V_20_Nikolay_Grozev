package com.example.catalog_notification_service.service;

import com.example.catalog_notification_service.client.BuyerContactClient;
import com.example.catalog_notification_service.contact.EmailStrategyCreator;
import com.example.catalog_notification_service.contact.PhoneStrategyCreator;
import com.example.catalog_notification_service.dto.NotificationResponse;
import com.example.catalog_notification_service.dto.PreferredChannel;
import com.example.catalog_notification_service.dto.UserContactResponse;
import com.example.catalog_notification_service.entity.Listing;
import com.example.catalog_notification_service.entity.Notification;
import com.example.catalog_notification_service.exception.AlreadyInterestedException;
import com.example.catalog_notification_service.exception.ListingNotFoundException;
import com.example.catalog_notification_service.exception.ListingSoldException;
import com.example.catalog_notification_service.exception.NotificationNotFoundException;
import com.example.catalog_notification_service.exception.OwnListingException;
import com.example.catalog_notification_service.repository.ListingRepository;
import com.example.catalog_notification_service.repository.NotificationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    private final UUID listingId = UUID.randomUUID();
    private final UUID sellerId = UUID.randomUUID();
    private final UUID buyerId = UUID.randomUUID();
    private final Listing listing = new Listing(sellerId, "Bike", "Red bike", BigDecimal.TEN, null, null);

    @Mock
    private ListingRepository listingRepository;
    @Mock
    private NotificationRepository notificationRepository;
    @Mock
    private BuyerContactClient contactClient;
    private NotificationService notificationService;

    // Built by hand, because @InjectMocks cannot fill the list of creators.
    @BeforeEach
    void createService() {
        notificationService = new NotificationService(listingRepository, notificationRepository, contactClient,
                List.of(new EmailStrategyCreator(), new PhoneStrategyCreator()));
    }

    @Test
    void interestNotifiesSeller() {
        givenListingExists();

        notificationService.showInterest(listingId, buyerId);

        verify(notificationRepository).save(any(Notification.class));
    }

    @Test
    void interestInMissingListingIsRejected() {
        when(listingRepository.findById(listingId)).thenReturn(Optional.empty());

        assertThrows(ListingNotFoundException.class,
                () -> notificationService.showInterest(listingId, buyerId));
    }

    @Test
    void interestInSoldListingIsRejected() {
        givenListingExists();
        listing.markSoldTo(UUID.randomUUID());

        assertThrows(ListingSoldException.class,
                () -> notificationService.showInterest(listingId, buyerId));
        verifyNoInteractions(notificationRepository);
    }

    @Test
    void sellerCannotBeInterestedInOwnListing() {
        givenListingExists();

        assertThrows(OwnListingException.class,
                () -> notificationService.showInterest(listingId, sellerId));
        verifyNoInteractions(notificationRepository);
    }

    @Test
    void repeatedInterestIsRejected() {
        givenListingExists();
        when(notificationRepository.save(any())).thenThrow(new DataIntegrityViolationException("duplicate"));

        assertThrows(AlreadyInterestedException.class,
                () -> notificationService.showInterest(listingId, buyerId));
    }

    @Test
    void notificationShowsContactInPreferredChannel() {
        givenOneNotification();
        UserContactResponse buyer = new UserContactResponse(buyerId, "Maria", "maria@example.com",
                "+359888123456", PreferredChannel.PHONE, 2);
        when(contactClient.findContacts(Set.of(buyerId))).thenReturn(Map.of(buyerId, buyer));

        NotificationResponse response = notificationService.getNotifications(sellerId, 0).getFirst();

        assertTrue(response.contactAvailable());
        assertEquals("tel:+359888123456", response.contact().link());
        assertEquals(2, response.reputationScore());
    }

    @Test
    void notificationWithoutBuyerContactIsStillListed() {
        givenOneNotification();
        when(contactClient.findContacts(Set.of(buyerId))).thenReturn(Map.of());

        NotificationResponse response = notificationService.getNotifications(sellerId, 0).getFirst();

        assertFalse(response.contactAvailable());
        assertNull(response.contact());
        assertNull(response.reputationScore());
    }

    @Test
    void ownNotificationIsMarkedAsRead() {
        Notification notification = new Notification(listing, buyerId);
        UUID notificationId = UUID.randomUUID();
        when(notificationRepository.findByIdAndSellerId(notificationId, sellerId))
                .thenReturn(Optional.of(notification));

        notificationService.markAsRead(notificationId, sellerId);

        assertTrue(notification.isRead());
    }

    @Test
    void anotherUsersNotificationIsNotFound() {
        UUID notificationId = UUID.randomUUID();
        when(notificationRepository.findByIdAndSellerId(notificationId, buyerId)).thenReturn(Optional.empty());

        assertThrows(NotificationNotFoundException.class,
                () -> notificationService.markAsRead(notificationId, buyerId));
    }

    private void givenListingExists() {
        when(listingRepository.findById(listingId)).thenReturn(Optional.of(listing));
    }

    private void givenOneNotification() {
        when(notificationRepository.findBySellerIdOrderByCreatedAtDesc(sellerId, PageRequest.of(0, 50)))
                .thenReturn(List.of(new Notification(listing, buyerId)));
    }
}

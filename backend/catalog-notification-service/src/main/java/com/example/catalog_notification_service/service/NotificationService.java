package com.example.catalog_notification_service.service;

import com.example.catalog_notification_service.client.BuyerContactClient;
import com.example.catalog_notification_service.contact.ContactStrategyCreator;
import com.example.catalog_notification_service.dto.ContactAction;
import com.example.catalog_notification_service.dto.NotificationResponse;
import com.example.catalog_notification_service.dto.PreferredChannel;
import com.example.catalog_notification_service.dto.UserContactResponse;
import com.example.catalog_notification_service.entity.Listing;
import com.example.catalog_notification_service.entity.ListingStatus;
import com.example.catalog_notification_service.entity.Notification;
import com.example.catalog_notification_service.exception.AlreadyInterestedException;
import com.example.catalog_notification_service.exception.ListingNotFoundException;
import com.example.catalog_notification_service.exception.ListingSoldException;
import com.example.catalog_notification_service.exception.NotificationNotFoundException;
import com.example.catalog_notification_service.exception.OwnListingException;
import com.example.catalog_notification_service.repository.ListingRepository;
import com.example.catalog_notification_service.repository.NotificationRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class NotificationService {

    private static final int PAGE_SIZE = 50;

    private final ListingRepository listingRepository;
    private final NotificationRepository notificationRepository;
    private final BuyerContactClient contactClient;
    private final Map<PreferredChannel, ContactStrategyCreator> creators;

    public NotificationService(ListingRepository listingRepository,
                               NotificationRepository notificationRepository,
                               BuyerContactClient contactClient,
                               List<ContactStrategyCreator> creators) {
        this.listingRepository = listingRepository;
        this.notificationRepository = notificationRepository;
        this.contactClient = contactClient;
        this.creators = creators.stream()
                .collect(Collectors.toMap(ContactStrategyCreator::channel, Function.identity()));
    }

    public void showInterest(UUID listingId, UUID buyerId) {
        Listing listing = listingRepository.findById(listingId)
                .orElseThrow(ListingNotFoundException::new);
        if (listing.getStatus() == ListingStatus.SOLD) {
            throw new ListingSoldException();
        }
        if (listing.getSellerId().equals(buyerId)) {
            throw new OwnListingException();
        }
        try {
            notificationRepository.save(new Notification(listing, buyerId));
        } catch (DataIntegrityViolationException exception) {
            // The unique constraint also stops two simultaneous clicks, which a check before saving would not.
            throw new AlreadyInterestedException();
        }
    }

    public List<NotificationResponse> getNotifications(UUID sellerId, int page) {
        List<Notification> notifications = notificationRepository
                .findBySellerIdOrderByCreatedAtDesc(sellerId, PageRequest.of(page, PAGE_SIZE));
        Set<UUID> buyerIds = notifications.stream()
                .map(Notification::getBuyerId)
                .collect(Collectors.toSet());
        Map<UUID, UserContactResponse> buyers = contactClient.findContacts(buyerIds);
        return notifications.stream()
                .map(notification -> toResponse(notification, buyers.get(notification.getBuyerId())))
                .toList();
    }

    @Transactional
    public void markAsRead(UUID notificationId, UUID sellerId) {
        // Searching by seller too: someone else's notification looks the same as a missing one.
        notificationRepository.findByIdAndSellerId(notificationId, sellerId)
                .orElseThrow(NotificationNotFoundException::new)
                .markAsRead();
    }

    private NotificationResponse toResponse(Notification notification, UserContactResponse buyer) {
        Listing listing = notification.getListing();
        boolean available = buyer != null;
        ContactAction action = available
                ? creators.get(buyer.preferredChannel()).createAction(buyer, listing.getTitle())
                : null;
        return new NotificationResponse(notification.getId(), listing.getId(), listing.getTitle(),
                notification.getBuyerId(), notification.isRead(), notification.getCreatedAt(),
                action, available, available ? buyer.reputationScore() : null);
    }
}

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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class DealService {

    private final ListingRepository listingRepository;
    private final NotificationRepository notificationRepository;
    private final ReputationReviewRepository reviewRepository;

    public DealService(ListingRepository listingRepository, NotificationRepository notificationRepository,
                       ReputationReviewRepository reviewRepository) {
        this.listingRepository = listingRepository;
        this.notificationRepository = notificationRepository;
        this.reviewRepository = reviewRepository;
    }

    // No save() call: changes to a loaded entity are written when the transaction commits.
    @Transactional
    public ListingResponse markSold(UUID listingId, UUID userId, UUID buyerId) {
        Listing listing = listingRepository.findForUpdateById(listingId)
                .orElseThrow(ListingNotFoundException::new);
        if (!listing.getSellerId().equals(userId)) {
            throw new NotSellerException();
        }
        if (listing.getStatus() == ListingStatus.SOLD) {
            throw new ListingSoldException();
        }
        if (!notificationRepository.existsByListingIdAndBuyerId(listingId, buyerId)) {
            throw new BuyerNotInterestedException();
        }
        listing.markSoldTo(buyerId);
        return ListingResponse.from(listing);
    }

    public List<DealResponse> getDeals(UUID userId) {
        Set<UUID> reviewedListingIds = reviewRepository.findListingIdsReviewedBy(userId);
        return listingRepository.findDeals(userId, ListingStatus.SOLD).stream()
                .map(listing -> new DealResponse(ListingResponse.from(listing),
                        reviewedListingIds.contains(listing.getId())))
                .toList();
    }
}

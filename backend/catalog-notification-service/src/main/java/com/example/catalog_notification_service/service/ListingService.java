package com.example.catalog_notification_service.service;

import com.example.catalog_notification_service.client.BuyerContactClient;
import com.example.catalog_notification_service.dto.CreateListingRequest;
import com.example.catalog_notification_service.dto.ListingDetailsResponse;
import com.example.catalog_notification_service.dto.ListingResponse;
import com.example.catalog_notification_service.dto.UserContactResponse;
import com.example.catalog_notification_service.entity.Listing;
import com.example.catalog_notification_service.entity.ListingStatus;
import com.example.catalog_notification_service.exception.ListingNotFoundException;
import com.example.catalog_notification_service.repository.ListingRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ListingService {

    private final ListingRepository listingRepository;
    private final BuyerContactClient contactClient;

    public ListingService(ListingRepository listingRepository, BuyerContactClient contactClient) {
        this.listingRepository = listingRepository;
        this.contactClient = contactClient;
    }

    public List<ListingDetailsResponse> getActiveListings() {
        List<Listing> listings = listingRepository.findByStatusOrderByCreatedAtDesc(ListingStatus.ACTIVE);
        Set<UUID> sellerIds = listings.stream()
                .map(Listing::getSellerId)
                .collect(Collectors.toSet());
        Map<UUID, UserContactResponse> sellers = contactClient.findContacts(sellerIds);
        return listings.stream()
                .map(listing -> toDetails(listing, Optional.ofNullable(sellers.get(listing.getSellerId()))))
                .toList();
    }

    public ListingDetailsResponse getListing(UUID id) {
        Listing listing = listingRepository.findById(id)
                .orElseThrow(ListingNotFoundException::new);
        return toDetails(listing, contactClient.findContact(listing.getSellerId()));
    }

    public ListingResponse createListing(UUID sellerId, CreateListingRequest request) {
        Listing listing = new Listing(sellerId, request.title(), request.description(), request.price(),
                request.meetingLocation(), request.meetingDate());
        return toResponse(listingRepository.save(listing));
    }

    private ListingDetailsResponse toDetails(Listing listing, Optional<UserContactResponse> seller) {
        return new ListingDetailsResponse(toResponse(listing),
                seller.map(UserContactResponse::fullName).orElse(null),
                seller.map(UserContactResponse::reputationScore).orElse(null));
    }

    private ListingResponse toResponse(Listing listing) {
        return new ListingResponse(listing.getId(), listing.getSellerId(), listing.getTitle(),
                listing.getDescription(), listing.getPrice(), listing.getMeetingLocation(),
                listing.getMeetingDate(), listing.getStatus(), listing.getCreatedAt());
    }
}

package com.example.catalog_notification_service.service;

import com.example.catalog_notification_service.dto.CreateListingRequest;
import com.example.catalog_notification_service.dto.ListingResponse;
import com.example.catalog_notification_service.entity.Listing;
import com.example.catalog_notification_service.entity.ListingStatus;
import com.example.catalog_notification_service.exception.ListingNotFoundException;
import com.example.catalog_notification_service.repository.ListingRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ListingService {

    private final ListingRepository listingRepository;

    public ListingService(ListingRepository listingRepository) {
        this.listingRepository = listingRepository;
    }

    public List<ListingResponse> getActiveListings() {
        return listingRepository.findByStatusOrderByCreatedAtDesc(ListingStatus.ACTIVE).stream()
                .map(this::toResponse)
                .toList();
    }

    public ListingResponse getListing(UUID id) {
        return listingRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(ListingNotFoundException::new);
    }

    public ListingResponse createListing(UUID sellerId, CreateListingRequest request) {
        Listing listing = new Listing(sellerId, request.title(), request.description(), request.price(),
                request.meetingLocation(), request.meetingDate());
        return toResponse(listingRepository.save(listing));
    }

    private ListingResponse toResponse(Listing listing) {
        return new ListingResponse(listing.getId(), listing.getSellerId(), listing.getTitle(),
                listing.getDescription(), listing.getPrice(), listing.getMeetingLocation(),
                listing.getMeetingDate(), listing.getStatus(), listing.getCreatedAt());
    }
}

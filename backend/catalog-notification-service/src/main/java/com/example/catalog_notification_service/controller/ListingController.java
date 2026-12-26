package com.example.catalog_notification_service.controller;

import com.example.catalog_notification_service.dto.CreateListingRequest;
import com.example.catalog_notification_service.dto.ListingDetailsResponse;
import com.example.catalog_notification_service.dto.ListingResponse;
import com.example.catalog_notification_service.service.ListingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/listings")
public class ListingController {

    private final ListingService listingService;

    public ListingController(ListingService listingService) {
        this.listingService = listingService;
    }

    @GetMapping
    public List<ListingDetailsResponse> getActiveListings() {
        return listingService.getActiveListings();
    }

    @GetMapping("/{id}")
    public ListingDetailsResponse getListing(@PathVariable UUID id) {
        return listingService.getListing(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ListingResponse createListing(@AuthenticationPrincipal Jwt jwt,
                                         @Valid @RequestBody CreateListingRequest request) {
        return listingService.createListing(UUID.fromString(jwt.getSubject()), request);
    }
}

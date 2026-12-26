package com.example.catalog_notification_service.dto;

// The seller fields are null when the auth service cannot be reached.
public record ListingDetailsResponse(
        ListingResponse listing,
        String sellerName,
        Integer sellerReputationScore) {
}

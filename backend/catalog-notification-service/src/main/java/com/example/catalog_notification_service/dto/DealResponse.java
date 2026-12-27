package com.example.catalog_notification_service.dto;

// reviewed: whether the current user has already rated the other side of this deal.
public record DealResponse(ListingResponse listing, boolean reviewed) {
}

package com.example.catalog_notification_service.exception;

public class ListingNotFoundException extends RuntimeException {

    public ListingNotFoundException() {
        super("Listing not found");
    }
}

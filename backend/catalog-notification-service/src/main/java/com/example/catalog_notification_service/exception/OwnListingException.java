package com.example.catalog_notification_service.exception;

public class OwnListingException extends RuntimeException {

    public OwnListingException() {
        super("You cannot show interest in your own listing");
    }
}

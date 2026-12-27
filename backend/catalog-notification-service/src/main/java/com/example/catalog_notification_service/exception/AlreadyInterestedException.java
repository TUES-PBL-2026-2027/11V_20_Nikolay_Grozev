package com.example.catalog_notification_service.exception;

public class AlreadyInterestedException extends RuntimeException {

    public AlreadyInterestedException() {
        super("You already contacted the seller about this listing");
    }
}

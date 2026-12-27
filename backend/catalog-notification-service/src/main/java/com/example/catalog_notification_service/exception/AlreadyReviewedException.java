package com.example.catalog_notification_service.exception;

public class AlreadyReviewedException extends RuntimeException {

    public AlreadyReviewedException() {
        super("You already reviewed this deal");
    }
}

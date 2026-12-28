package com.example.catalog_notification_service.exception;

public class ListingSoldException extends RuntimeException {

    public ListingSoldException() {
        super("Listing is already sold");
    }
}

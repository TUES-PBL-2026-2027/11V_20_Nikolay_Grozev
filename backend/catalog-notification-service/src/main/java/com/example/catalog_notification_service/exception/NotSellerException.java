package com.example.catalog_notification_service.exception;

public class NotSellerException extends RuntimeException {

    public NotSellerException() {
        super("Only the seller can mark this listing as sold");
    }
}

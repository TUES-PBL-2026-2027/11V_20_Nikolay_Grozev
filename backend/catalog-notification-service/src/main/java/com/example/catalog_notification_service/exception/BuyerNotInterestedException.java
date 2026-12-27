package com.example.catalog_notification_service.exception;

public class BuyerNotInterestedException extends RuntimeException {

    public BuyerNotInterestedException() {
        super("This user has not contacted you about the listing");
    }
}

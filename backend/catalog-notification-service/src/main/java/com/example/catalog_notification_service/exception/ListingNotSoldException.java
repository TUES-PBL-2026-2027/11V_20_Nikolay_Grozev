package com.example.catalog_notification_service.exception;

public class ListingNotSoldException extends RuntimeException {

    public ListingNotSoldException() {
        super("Only a sold listing can be reviewed");
    }
}

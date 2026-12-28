package com.example.catalog_notification_service.exception;

public class NotDealParticipantException extends RuntimeException {

    public NotDealParticipantException() {
        super("Only the seller or the buyer can review this deal");
    }
}

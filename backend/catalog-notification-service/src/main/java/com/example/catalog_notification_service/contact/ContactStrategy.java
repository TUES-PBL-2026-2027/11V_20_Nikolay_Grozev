package com.example.catalog_notification_service.contact;

import com.example.catalog_notification_service.dto.ContactAction;
import com.example.catalog_notification_service.dto.UserContactResponse;

public interface ContactStrategy {

    ContactAction toAction(UserContactResponse contact, String listingTitle);
}

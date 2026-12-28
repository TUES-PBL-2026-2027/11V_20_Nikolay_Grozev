package com.example.catalog_notification_service.contact;

import com.example.catalog_notification_service.dto.ContactAction;
import com.example.catalog_notification_service.dto.UserContactResponse;

public class PhoneContactStrategy implements ContactStrategy {

    // A phone call has no subject, so the listing title is not used.
    @Override
    public ContactAction toAction(UserContactResponse contact, String listingTitle) {
        return new ContactAction("Call " + contact.fullName(), "tel:" + contact.phone());
    }
}

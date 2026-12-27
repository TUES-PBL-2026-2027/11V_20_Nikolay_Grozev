package com.example.catalog_notification_service.contact;

import com.example.catalog_notification_service.dto.ContactAction;
import com.example.catalog_notification_service.dto.PreferredChannel;
import com.example.catalog_notification_service.dto.UserContactResponse;

public abstract class ContactStrategyCreator {

    public abstract PreferredChannel channel();

    /** The factory method: each subclass decides which strategy to create. */
    protected abstract ContactStrategy createStrategy();

    public ContactAction createAction(UserContactResponse contact, String listingTitle) {
        return createStrategy().toAction(contact, listingTitle);
    }
}

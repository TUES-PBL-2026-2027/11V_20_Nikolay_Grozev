package com.example.catalog_notification_service.contact;

import com.example.catalog_notification_service.dto.ContactAction;
import com.example.catalog_notification_service.dto.UserContactResponse;
import org.springframework.web.util.UriUtils;

import java.nio.charset.StandardCharsets;

public class EmailContactStrategy implements ContactStrategy {

    @Override
    public ContactAction toAction(UserContactResponse contact, String listingTitle) {
        // Encoded, so that a title with "&" or spaces cannot break the link.
        String subject = UriUtils.encode(listingTitle, StandardCharsets.UTF_8);
        return new ContactAction("Email " + contact.fullName(),
                "mailto:" + contact.email() + "?subject=" + subject);
    }
}

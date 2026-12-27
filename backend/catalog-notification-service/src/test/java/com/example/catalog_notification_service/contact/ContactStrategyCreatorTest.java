package com.example.catalog_notification_service.contact;

import com.example.catalog_notification_service.dto.ContactAction;
import com.example.catalog_notification_service.dto.PreferredChannel;
import com.example.catalog_notification_service.dto.UserContactResponse;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ContactStrategyCreatorTest {

    private final UserContactResponse buyer = new UserContactResponse(UUID.randomUUID(), "Ivan Petrov",
            "ivan@example.com", "+359888123456", PreferredChannel.EMAIL, 0);

    @Test
    void emailCreatorBuildsMailtoLinkWithEncodedSubject() {
        ContactStrategyCreator creator = new EmailStrategyCreator();

        ContactAction action = creator.createAction(buyer, "Bike & helmet");

        assertEquals(PreferredChannel.EMAIL, creator.channel());
        assertEquals(new ContactAction("Email Ivan Petrov",
                "mailto:ivan@example.com?subject=Bike%20%26%20helmet"), action);
    }

    @Test
    void phoneCreatorBuildsTelLink() {
        ContactStrategyCreator creator = new PhoneStrategyCreator();

        ContactAction action = creator.createAction(buyer, "Bike");

        assertEquals(PreferredChannel.PHONE, creator.channel());
        assertEquals(new ContactAction("Call Ivan Petrov", "tel:+359888123456"), action);
    }
}

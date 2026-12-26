package com.example.catalog_notification_service.client;

import com.example.catalog_notification_service.dto.UserContactResponse;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public interface BuyerContactClient {

    /** Empty when the auth service cannot provide the contact. */
    Optional<UserContactResponse> findContact(UUID userId);

    /** Contacts by user id, fetched in one request. Missing users have no entry. */
    Map<UUID, UserContactResponse> findContacts(Collection<UUID> userIds);
}

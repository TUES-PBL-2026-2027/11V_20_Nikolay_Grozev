package com.example.catalog_notification_service.repository;

import com.example.catalog_notification_service.entity.Notification;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NotificationRepository extends JpaRepository<Notification, UUID> {

    // The listing is loaded in the same query, because its title is needed for every notification.
    @EntityGraph(attributePaths = "listing")
    List<Notification> findBySellerIdOrderByCreatedAtDesc(UUID sellerId, Pageable pageable);

    Optional<Notification> findByIdAndSellerId(UUID id, UUID sellerId);

    boolean existsByListingIdAndBuyerId(UUID listingId, UUID buyerId);
}

package com.example.catalog_notification_service.repository;

import com.example.catalog_notification_service.entity.Listing;
import com.example.catalog_notification_service.entity.ListingStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ListingRepository extends JpaRepository<Listing, UUID> {

    List<Listing> findByStatusOrderByCreatedAtDesc(ListingStatus status);

    // Locks the row until the transaction ends, so two simultaneous sales cannot both succeed.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Listing> findForUpdateById(UUID id);

    @Query("""
            select listing from Listing listing
            where listing.status = :status and (listing.sellerId = :userId or listing.buyerId = :userId)
            order by listing.createdAt desc
            """)
    List<Listing> findDeals(UUID userId, ListingStatus status);
}

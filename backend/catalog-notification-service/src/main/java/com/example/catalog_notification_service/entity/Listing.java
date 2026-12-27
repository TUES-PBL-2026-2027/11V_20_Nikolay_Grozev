package com.example.catalog_notification_service.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "listings")
public class Listing {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private UUID sellerId;

    private UUID buyerId;

    private String title;

    private String description;

    private BigDecimal price;

    private String meetingLocation;

    private Instant meetingDate;

    @Enumerated(EnumType.STRING)
    private ListingStatus status;

    private Instant createdAt;

    protected Listing() {
    }

    public Listing(UUID sellerId, String title, String description, BigDecimal price,
                   String meetingLocation, Instant meetingDate) {
        this.sellerId = sellerId;
        this.title = title;
        this.description = description;
        this.price = price;
        this.meetingLocation = meetingLocation;
        this.meetingDate = meetingDate;
        this.status = ListingStatus.ACTIVE;
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getSellerId() {
        return sellerId;
    }

    public UUID getBuyerId() {
        return buyerId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public String getMeetingLocation() {
        return meetingLocation;
    }

    public Instant getMeetingDate() {
        return meetingDate;
    }

    public ListingStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void markSoldTo(UUID buyerId) {
        this.buyerId = buyerId;
        this.status = ListingStatus.SOLD;
    }
}

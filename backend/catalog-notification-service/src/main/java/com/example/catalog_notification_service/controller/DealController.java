package com.example.catalog_notification_service.controller;

import com.example.catalog_notification_service.dto.DealResponse;
import com.example.catalog_notification_service.dto.ListingResponse;
import com.example.catalog_notification_service.dto.MarkSoldRequest;
import com.example.catalog_notification_service.service.DealService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class DealController {

    private final DealService dealService;

    public DealController(DealService dealService) {
        this.dealService = dealService;
    }

    @PostMapping("/listings/{id}/sold")
    public ListingResponse markSold(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt,
                                    @Valid @RequestBody MarkSoldRequest request) {
        return dealService.markSold(id, UUID.fromString(jwt.getSubject()), request.buyerId());
    }

    @GetMapping("/deals")
    public List<DealResponse> getDeals(@AuthenticationPrincipal Jwt jwt) {
        return dealService.getDeals(UUID.fromString(jwt.getSubject()));
    }
}

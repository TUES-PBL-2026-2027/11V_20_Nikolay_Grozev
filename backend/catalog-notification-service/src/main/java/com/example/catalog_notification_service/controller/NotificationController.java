package com.example.catalog_notification_service.controller;

import com.example.catalog_notification_service.dto.NotificationResponse;
import com.example.catalog_notification_service.service.NotificationService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class NotificationController {

    // Far beyond any real use; a much larger number would overflow the database offset.
    private static final int MAX_PAGE = 1_000_000;

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @PostMapping("/listings/{id}/interest")
    @ResponseStatus(HttpStatus.CREATED)
    public void showInterest(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt) {
        notificationService.showInterest(id, UUID.fromString(jwt.getSubject()));
    }

    @GetMapping("/notifications")
    public List<NotificationResponse> getNotifications(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(defaultValue = "0") @Min(0) @Max(MAX_PAGE) int page) {
        return notificationService.getNotifications(UUID.fromString(jwt.getSubject()), page);
    }

    @PatchMapping("/notifications/{id}/read")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void markAsRead(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt) {
        notificationService.markAsRead(id, UUID.fromString(jwt.getSubject()));
    }
}

package com.example.catalog_notification_service.controller;

import com.example.catalog_notification_service.dto.CreateReviewRequest;
import com.example.catalog_notification_service.dto.ReviewResponse;
import com.example.catalog_notification_service.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewResponse createReview(@AuthenticationPrincipal Jwt jwt,
                                       @Valid @RequestBody CreateReviewRequest request) {
        return reviewService.createReview(UUID.fromString(jwt.getSubject()), request);
    }

    @GetMapping
    public List<ReviewResponse> getReviews(@RequestParam UUID userId) {
        return reviewService.getReviews(userId);
    }
}

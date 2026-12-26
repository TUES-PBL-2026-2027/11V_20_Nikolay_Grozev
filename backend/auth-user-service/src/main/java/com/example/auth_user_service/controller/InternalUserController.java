package com.example.auth_user_service.controller;

import com.example.auth_user_service.dto.ContactsRequest;
import com.example.auth_user_service.dto.ProfileResponse;
import com.example.auth_user_service.dto.ReputationUpdateRequest;
import com.example.auth_user_service.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

// Called by the other service only; access is checked by InternalSecurityConfig.
@RestController
@RequestMapping("/internal/users")
public class InternalUserController {

    private final UserService userService;

    public InternalUserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/{userId}/contact")
    public ProfileResponse contact(@PathVariable UUID userId) {
        return userService.getProfile(userId);
    }

    // POST, because hundreds of ids would not fit in a URL.
    @PostMapping("/contacts")
    public List<ProfileResponse> contacts(@Valid @RequestBody ContactsRequest request) {
        return userService.getProfiles(request.userIds());
    }

    @PutMapping("/{userId}/reputation")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateReputation(@PathVariable UUID userId,
                                 @Valid @RequestBody ReputationUpdateRequest request) {
        userService.updateReputation(userId, request.reputationScore());
    }
}

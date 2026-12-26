package com.example.auth_user_service.dto;

import com.example.auth_user_service.entity.PreferredChannel;

import java.util.UUID;

public record ProfileResponse(
        UUID userId,
        String fullName,
        String email,
        String phone,
        PreferredChannel preferredChannel,
        int reputationScore) {
}

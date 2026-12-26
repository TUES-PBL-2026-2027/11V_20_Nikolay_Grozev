package com.example.auth_user_service.dto;

import java.util.UUID;

public record UserResponse(UUID id, String fullName, String email) {
}

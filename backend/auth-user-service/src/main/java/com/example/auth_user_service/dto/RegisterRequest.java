package com.example.auth_user_service.dto;

import com.example.auth_user_service.entity.PreferredChannel;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.nio.charset.StandardCharsets;

public record RegisterRequest(
        @NotBlank @Size(max = 100) String fullName,
        @NotBlank @Email @Size(max = 254) String email,
        @NotBlank @Size(min = 8) String password,
        @Pattern(regexp = "\\+?[0-9]{6,15}") String phone,
        PreferredChannel preferredChannel) {

    private static final int BCRYPT_MAX_BYTES = 72;

    // Counted in bytes, not characters: a Cyrillic letter takes 2 bytes.
    @AssertTrue(message = "password is too long")
    public boolean isPasswordWithinBcryptLimit() {
        return password == null || password.getBytes(StandardCharsets.UTF_8).length <= BCRYPT_MAX_BYTES;
    }

    @AssertTrue(message = "phone is required when the preferred channel is PHONE")
    public boolean isPhonePresentForPhoneChannel() {
        return preferredChannel != PreferredChannel.PHONE || phone != null;
    }
}

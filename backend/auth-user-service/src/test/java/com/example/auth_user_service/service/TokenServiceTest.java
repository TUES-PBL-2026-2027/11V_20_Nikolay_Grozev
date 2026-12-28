package com.example.auth_user_service.service;

import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TokenServiceTest {

    @Test
    void tokenCarriesUserIdAndExpiresAfterLifetime() throws NoSuchAlgorithmException {
        // A random key for this run only: no secret is written in the code.
        SecretKey key = KeyGenerator.getInstance("HmacSHA256").generateKey();
        Duration lifetime = Duration.ofHours(1);
        TokenService tokenService = new TokenService(NimbusJwtEncoder.withSecretKey(key).build(), lifetime);
        UUID userId = UUID.randomUUID();

        Jwt token = NimbusJwtDecoder.withSecretKey(key).build().decode(tokenService.createToken(userId));

        assertEquals(userId.toString(), token.getSubject());
        assertEquals(lifetime, Duration.between(token.getIssuedAt(), token.getExpiresAt()));
    }
}

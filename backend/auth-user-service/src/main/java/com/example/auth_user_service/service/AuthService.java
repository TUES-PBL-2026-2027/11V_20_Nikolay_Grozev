package com.example.auth_user_service.service;

import com.example.auth_user_service.dto.LoginRequest;
import com.example.auth_user_service.dto.RegisterRequest;
import com.example.auth_user_service.dto.TokenResponse;
import com.example.auth_user_service.dto.UserResponse;
import com.example.auth_user_service.entity.PreferredChannel;
import com.example.auth_user_service.entity.User;
import com.example.auth_user_service.entity.UserContact;
import com.example.auth_user_service.exception.EmailAlreadyUsedException;
import com.example.auth_user_service.exception.InvalidCredentialsException;
import com.example.auth_user_service.repository.UserContactRepository;
import com.example.auth_user_service.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final UserContactRepository contactRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    public AuthService(UserRepository userRepository, UserContactRepository contactRepository,
                       PasswordEncoder passwordEncoder, TokenService tokenService) {
        this.userRepository = userRepository;
        this.contactRepository = contactRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        String email = normalize(request.email());
        if (contactRepository.existsByEmail(email)) {
            throw new EmailAlreadyUsedException();
        }
        String passwordHash = passwordEncoder.encode(request.password());
        User user = userRepository.save(new User(passwordHash, request.fullName()));
        PreferredChannel channel = Objects.requireNonNullElse(request.preferredChannel(), PreferredChannel.EMAIL);
        contactRepository.save(new UserContact(user, email, request.phone(), channel));
        return new UserResponse(user.getId(), user.getFullName(), email);
    }

    public TokenResponse login(LoginRequest request) {
        // Unknown email and wrong password give the same error, so nobody can probe which emails exist.
        UUID userId = contactRepository.findByEmail(normalize(request.email()))
                .map(UserContact::getUser)
                .filter(user -> passwordEncoder.matches(request.password(), user.getPasswordHash()))
                .map(User::getId)
                .orElseThrow(InvalidCredentialsException::new);
        return new TokenResponse(tokenService.createToken(userId));
    }

    private String normalize(String email) {
        return email.toLowerCase(Locale.ROOT);
    }
}

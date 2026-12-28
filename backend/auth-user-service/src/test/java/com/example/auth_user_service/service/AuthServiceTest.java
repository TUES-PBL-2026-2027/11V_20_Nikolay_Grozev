package com.example.auth_user_service.service;

import com.example.auth_user_service.dto.LoginRequest;
import com.example.auth_user_service.dto.RegisterRequest;
import com.example.auth_user_service.dto.UserResponse;
import com.example.auth_user_service.entity.PreferredChannel;
import com.example.auth_user_service.entity.User;
import com.example.auth_user_service.entity.UserContact;
import com.example.auth_user_service.exception.EmailAlreadyUsedException;
import com.example.auth_user_service.exception.InvalidCredentialsException;
import com.example.auth_user_service.repository.UserContactRepository;
import com.example.auth_user_service.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    private static final String PASSWORD = "test-password";

    @Mock
    private UserRepository userRepository;
    @Mock
    private UserContactRepository contactRepository;
    @Mock
    private TokenService tokenService;
    // A spy is a real object, so the test checks real BCrypt hashing.
    @Spy
    private PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    @InjectMocks
    private AuthService authService;

    @Test
    void registerStoresHashedPasswordAndLowercaseEmail() {
        givenUserSaveSucceeds();

        UserResponse response = authService.register(
                new RegisterRequest("Ivan Petrov", "Ivan@Example.com", PASSWORD, null, null));

        assertEquals("ivan@example.com", response.email());
        ArgumentCaptor<UserContact> contact = ArgumentCaptor.forClass(UserContact.class);
        verify(contactRepository).save(contact.capture());
        assertEquals(PreferredChannel.EMAIL, contact.getValue().getPreferredChannel());
        assertTrue(passwordEncoder.matches(PASSWORD, contact.getValue().getUser().getPasswordHash()));
    }

    @Test
    void registerKeepsChosenChannel() {
        givenUserSaveSucceeds();

        authService.register(new RegisterRequest("Ivan", "ivan@example.com", PASSWORD,
                "+359888123456", PreferredChannel.PHONE));

        ArgumentCaptor<UserContact> contact = ArgumentCaptor.forClass(UserContact.class);
        verify(contactRepository).save(contact.capture());
        assertEquals(PreferredChannel.PHONE, contact.getValue().getPreferredChannel());
    }

    @Test
    void usedEmailIsRejected() {
        when(contactRepository.existsByEmail("ivan@example.com")).thenReturn(true);

        assertThrows(EmailAlreadyUsedException.class, () -> authService.register(
                new RegisterRequest("Ivan", "IVAN@example.com", PASSWORD, null, null)));
        verifyNoInteractions(userRepository);
    }

    @Test
    void loginWithCorrectPasswordReturnsToken() {
        UUID userId = givenRegisteredUser();
        when(tokenService.createToken(userId)).thenReturn("token");

        assertEquals("token", authService.login(new LoginRequest("Ivan@example.com", PASSWORD)).token());
    }

    @Test
    void wrongPasswordIsRejected() {
        givenRegisteredUser();

        assertThrows(InvalidCredentialsException.class,
                () -> authService.login(new LoginRequest("ivan@example.com", "wrong-password")));
        verifyNoInteractions(tokenService);
    }

    @Test
    void unknownEmailIsRejected() {
        when(contactRepository.findByEmail("nobody@example.com")).thenReturn(Optional.empty());

        assertThrows(InvalidCredentialsException.class,
                () -> authService.login(new LoginRequest("nobody@example.com", PASSWORD)));
    }

    private void givenUserSaveSucceeds() {
        when(userRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
    }

    // The database assigns the id, so a test has to set it by hand.
    private UUID givenRegisteredUser() {
        UUID userId = UUID.randomUUID();
        User user = new User(passwordEncoder.encode(PASSWORD), "Ivan");
        ReflectionTestUtils.setField(user, "id", userId);
        UserContact contact = new UserContact(user, "ivan@example.com", null, PreferredChannel.EMAIL);
        when(contactRepository.findByEmail("ivan@example.com")).thenReturn(Optional.of(contact));
        return userId;
    }
}

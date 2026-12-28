package com.example.auth_user_service.service;

import com.example.auth_user_service.dto.ProfileResponse;
import com.example.auth_user_service.entity.PreferredChannel;
import com.example.auth_user_service.entity.User;
import com.example.auth_user_service.entity.UserContact;
import com.example.auth_user_service.exception.UserNotFoundException;
import com.example.auth_user_service.repository.UserContactRepository;
import com.example.auth_user_service.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    private final UUID userId = UUID.randomUUID();
    private final User user = new User("hash", "Ivan");
    private final UserContact contact =
            new UserContact(user, "ivan@example.com", "+359888123456", PreferredChannel.PHONE);

    @Mock
    private UserRepository userRepository;
    @Mock
    private UserContactRepository contactRepository;
    @InjectMocks
    private UserService userService;

    @Test
    void profileCombinesUserAndContact() {
        user.setReputationScore(2);
        when(contactRepository.findByUserId(userId)).thenReturn(Optional.of(contact));

        ProfileResponse profile = userService.getProfile(userId);

        assertEquals("Ivan", profile.fullName());
        assertEquals("ivan@example.com", profile.email());
        assertEquals("+359888123456", profile.phone());
        assertEquals(PreferredChannel.PHONE, profile.preferredChannel());
        assertEquals(2, profile.reputationScore());
    }

    @Test
    void missingProfileIsRejected() {
        when(contactRepository.findByUserId(userId)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.getProfile(userId));
    }

    @Test
    void unknownIdsAreLeftOutOfProfiles() {
        List<UUID> userIds = List.of(userId, UUID.randomUUID());
        when(contactRepository.findByUserIdIn(userIds)).thenReturn(List.of(contact));

        assertEquals(1, userService.getProfiles(userIds).size());
    }

    @Test
    void reputationIsUpdated() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        userService.updateReputation(userId, 5);

        assertEquals(5, user.getReputationScore());
    }

    @Test
    void reputationOfMissingUserIsRejected() {
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.updateReputation(userId, 5));
    }
}

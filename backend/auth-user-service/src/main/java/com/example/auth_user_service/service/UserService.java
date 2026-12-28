package com.example.auth_user_service.service;

import com.example.auth_user_service.dto.ProfileResponse;
import com.example.auth_user_service.entity.User;
import com.example.auth_user_service.entity.UserContact;
import com.example.auth_user_service.exception.UserNotFoundException;
import com.example.auth_user_service.repository.UserContactRepository;
import com.example.auth_user_service.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final UserContactRepository contactRepository;

    public UserService(UserRepository userRepository, UserContactRepository contactRepository) {
        this.userRepository = userRepository;
        this.contactRepository = contactRepository;
    }

    public ProfileResponse getProfile(UUID userId) {
        return contactRepository.findByUserId(userId)
                .map(this::toProfile)
                .orElseThrow(UserNotFoundException::new);
    }

    /** Unknown ids are left out of the result. */
    public List<ProfileResponse> getProfiles(List<UUID> userIds) {
        return contactRepository.findByUserIdIn(userIds).stream()
                .map(this::toProfile)
                .toList();
    }

    @Transactional
    public void updateReputation(UUID userId, int reputationScore) {
        User user = userRepository.findById(userId)
                .orElseThrow(UserNotFoundException::new);
        // No save() needed: a changed entity is written when the transaction commits.
        user.setReputationScore(reputationScore);
    }

    private ProfileResponse toProfile(UserContact contact) {
        User user = contact.getUser();
        return new ProfileResponse(user.getId(), user.getFullName(), contact.getEmail(), contact.getPhone(),
                contact.getPreferredChannel(), user.getReputationScore());
    }
}

package com.example.auth_user_service.repository;

import com.example.auth_user_service.entity.UserContact;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserContactRepository extends JpaRepository<UserContact, UUID> {

    boolean existsByEmail(String email);

    Optional<UserContact> findByEmail(String email);

    Optional<UserContact> findByUserId(UUID userId);

    // Loads the users in the same query; without it there is one extra query per contact.
    @EntityGraph(attributePaths = "user")
    List<UserContact> findByUserIdIn(List<UUID> userIds);
}

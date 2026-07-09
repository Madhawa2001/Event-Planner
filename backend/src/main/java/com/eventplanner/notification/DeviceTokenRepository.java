package com.eventplanner.notification;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeviceTokenRepository extends JpaRepository<DeviceToken, UUID> {

    @EntityGraph(attributePaths = {"user"})
    Optional<DeviceToken> findByUser_IdAndToken(UUID userId, String token);

    @EntityGraph(attributePaths = {"user"})
    List<DeviceToken> findByUser_IdAndActiveTrue(UUID userId);

    long countByUser_IdAndTokenAndActiveTrue(UUID userId, String token);
}

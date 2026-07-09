package com.eventplanner.media;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MediaRepository extends JpaRepository<Media, UUID> {

    @EntityGraph(attributePaths = {"event", "event.host", "uploadedBy"})
    List<Media> findByEvent_IdAndStatusOrderByCreatedAtDesc(UUID eventId, MediaStatus status);

    @EntityGraph(attributePaths = {"event", "event.host", "uploadedBy"})
    Optional<Media> findWithEventById(UUID id);
}

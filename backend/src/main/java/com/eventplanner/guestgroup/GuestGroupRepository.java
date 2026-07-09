package com.eventplanner.guestgroup;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GuestGroupRepository extends JpaRepository<GuestGroup, UUID> {

    @EntityGraph(attributePaths = {"event", "event.host", "createdBy"})
    java.util.List<GuestGroup> findByEvent_IdOrderByNameAsc(UUID eventId);

    @EntityGraph(attributePaths = {"event", "event.host", "createdBy"})
    Optional<GuestGroup> findWithEventById(UUID id);

    boolean existsByEvent_IdAndNameIgnoreCase(UUID eventId, String name);
}

package com.eventplanner.rsvp;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RsvpRepository extends JpaRepository<Rsvp, UUID> {

    @EntityGraph(attributePaths = {"event", "event.host", "user"})
    Optional<Rsvp> findByEvent_IdAndUser_Id(UUID eventId, UUID userId);

    @EntityGraph(attributePaths = {"event", "event.host", "user"})
    List<Rsvp> findByEvent_IdOrderByUpdatedAtDesc(UUID eventId);
}

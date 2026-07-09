package com.eventplanner.poll;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PollRepository extends JpaRepository<Poll, UUID> {

    @EntityGraph(attributePaths = {"event", "event.host", "createdBy", "options"})
    List<Poll> findByEvent_IdOrderByCreatedAtDesc(UUID eventId);

    @EntityGraph(attributePaths = {"event", "event.host", "createdBy", "options"})
    Optional<Poll> findWithOptionsById(UUID id);
}

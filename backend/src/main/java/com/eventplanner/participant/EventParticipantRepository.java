package com.eventplanner.participant;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventParticipantRepository extends JpaRepository<EventParticipant, UUID> {

    Optional<EventParticipant> findByEvent_IdAndUser_Id(UUID eventId, UUID userId);

    long countByEvent_Id(UUID eventId);

    @EntityGraph(attributePaths = {"event", "event.host"})
    List<EventParticipant> findByUser_IdOrderByEvent_StartTimeAsc(UUID userId);

    @EntityGraph(attributePaths = {"user"})
    List<EventParticipant> findByEvent_Id(UUID eventId);
}

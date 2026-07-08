package com.eventplanner.eventsettings;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventSettingsRepository extends JpaRepository<EventSettings, UUID> {

    @EntityGraph(attributePaths = {"event", "event.host"})
    Optional<EventSettings> findByEvent_Id(UUID eventId);

    boolean existsByEvent_Id(UUID eventId);
}

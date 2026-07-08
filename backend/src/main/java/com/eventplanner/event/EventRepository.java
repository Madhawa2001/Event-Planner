package com.eventplanner.event;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventRepository extends JpaRepository<Event, UUID> {

    @EntityGraph(attributePaths = "host")
    Optional<Event> findWithHostById(UUID id);

    List<Event> findByHost_IdOrderByStartTimeAsc(UUID hostId);
}

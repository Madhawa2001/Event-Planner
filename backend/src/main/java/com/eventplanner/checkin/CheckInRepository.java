package com.eventplanner.checkin;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CheckInRepository extends JpaRepository<CheckIn, UUID> {

    @EntityGraph(attributePaths = {"event", "event.host", "user", "checkedInBy"})
    Optional<CheckIn> findByEvent_IdAndUser_Id(UUID eventId, UUID userId);

    @EntityGraph(attributePaths = {"event", "event.host", "user", "checkedInBy"})
    List<CheckIn> findByEvent_IdOrderByCheckedInAtDesc(UUID eventId);

    long countByEvent_Id(UUID eventId);
}

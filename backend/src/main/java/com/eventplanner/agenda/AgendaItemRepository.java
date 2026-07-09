package com.eventplanner.agenda;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AgendaItemRepository extends JpaRepository<AgendaItem, UUID> {

    @EntityGraph(attributePaths = {"event", "event.host"})
    @Query("""
            select agendaItem
            from AgendaItem agendaItem
            where agendaItem.event.id = :eventId
            order by
                case when agendaItem.startTime is null then 1 else 0 end,
                agendaItem.startTime asc,
                agendaItem.sortOrder asc,
                agendaItem.createdAt asc
            """)
    List<AgendaItem> findByEventIdOrdered(@Param("eventId") UUID eventId);

    @EntityGraph(attributePaths = {"event", "event.host"})
    Optional<AgendaItem> findWithEventById(UUID id);
}

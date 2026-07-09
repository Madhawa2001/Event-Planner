package com.eventplanner.announcement;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AnnouncementRepository extends JpaRepository<Announcement, UUID> {

    @EntityGraph(attributePaths = {"event", "event.host", "createdBy", "targetGroup"})
    @Query("""
            select announcement
            from Announcement announcement
            where announcement.event.id = :eventId
            order by
                announcement.pinned desc,
                case announcement.priority
                    when com.eventplanner.announcement.AnnouncementPriority.URGENT then 0
                    when com.eventplanner.announcement.AnnouncementPriority.HIGH then 1
                    when com.eventplanner.announcement.AnnouncementPriority.NORMAL then 2
                    when com.eventplanner.announcement.AnnouncementPriority.LOW then 3
                    else 4
                end,
                announcement.createdAt desc
            """)
    List<Announcement> findByEventIdOrdered(@Param("eventId") UUID eventId);

    @EntityGraph(attributePaths = {"event", "event.host", "createdBy", "targetGroup"})
    Optional<Announcement> findWithEventById(UUID id);
}

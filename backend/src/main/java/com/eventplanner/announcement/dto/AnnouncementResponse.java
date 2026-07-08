package com.eventplanner.announcement.dto;

import com.eventplanner.announcement.Announcement;
import com.eventplanner.announcement.AnnouncementPriority;
import java.time.Instant;
import java.util.UUID;

public record AnnouncementResponse(
        UUID id,
        UUID eventId,
        UUID createdBy,
        String title,
        String message,
        AnnouncementPriority priority,
        boolean pinned,
        Instant createdAt,
        Instant updatedAt
) {
    public static AnnouncementResponse from(Announcement announcement) {
        return new AnnouncementResponse(
                announcement.getId(),
                announcement.getEvent().getId(),
                announcement.getCreatedBy().getId(),
                announcement.getTitle(),
                announcement.getMessage(),
                announcement.getPriority(),
                announcement.isPinned(),
                announcement.getCreatedAt(),
                announcement.getUpdatedAt()
        );
    }
}

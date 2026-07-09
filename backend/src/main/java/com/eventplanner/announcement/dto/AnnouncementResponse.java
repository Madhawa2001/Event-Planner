package com.eventplanner.announcement.dto;

import com.eventplanner.announcement.Announcement;
import com.eventplanner.announcement.AnnouncementPriority;
import com.eventplanner.announcement.AnnouncementTargetType;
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
        AnnouncementTargetType targetType,
        UUID targetGroupId,
        Instant createdAt,
        Instant updatedAt
) {
    public static AnnouncementResponse from(Announcement announcement) {
        UUID targetGroupId = announcement.getTargetGroup() == null ? null : announcement.getTargetGroup().getId();
        return new AnnouncementResponse(
                announcement.getId(),
                announcement.getEvent().getId(),
                announcement.getCreatedBy().getId(),
                announcement.getTitle(),
                announcement.getMessage(),
                announcement.getPriority(),
                announcement.isPinned(),
                announcement.getTargetType(),
                targetGroupId,
                announcement.getCreatedAt(),
                announcement.getUpdatedAt()
        );
    }
}

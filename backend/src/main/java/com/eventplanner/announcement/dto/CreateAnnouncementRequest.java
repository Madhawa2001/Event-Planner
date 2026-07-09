package com.eventplanner.announcement.dto;

import com.eventplanner.announcement.AnnouncementPriority;
import com.eventplanner.announcement.AnnouncementTargetType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record CreateAnnouncementRequest(
        @Size(max = 200)
        String title,

        @NotBlank
        @Size(max = 2000)
        String message,

        AnnouncementPriority priority,

        Boolean pinned,

        AnnouncementTargetType targetType,

        UUID targetGroupId
) {
}

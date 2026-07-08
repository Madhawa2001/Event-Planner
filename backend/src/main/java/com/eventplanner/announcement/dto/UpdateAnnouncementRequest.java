package com.eventplanner.announcement.dto;

import com.eventplanner.announcement.AnnouncementPriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateAnnouncementRequest(
        @Size(max = 200)
        String title,

        @NotBlank
        @Size(max = 2000)
        String message,

        AnnouncementPriority priority,

        Boolean pinned
) {
}

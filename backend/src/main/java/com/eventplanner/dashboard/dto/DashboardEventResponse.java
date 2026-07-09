package com.eventplanner.dashboard.dto;

import com.eventplanner.event.Event;
import com.eventplanner.event.EventType;
import com.eventplanner.event.EventVisibility;
import java.time.Instant;
import java.util.UUID;

public record DashboardEventResponse(
        UUID id,
        String title,
        EventType type,
        String description,
        Instant startTime,
        Instant endTime,
        String locationName,
        String coverImageUrl,
        EventVisibility visibility
) {
    public static DashboardEventResponse from(Event event) {
        return new DashboardEventResponse(
                event.getId(),
                event.getTitle(),
                event.getType(),
                event.getDescription(),
                event.getStartTime(),
                event.getEndTime(),
                event.getLocationName(),
                event.getCoverImageUrl(),
                event.getVisibility()
        );
    }
}

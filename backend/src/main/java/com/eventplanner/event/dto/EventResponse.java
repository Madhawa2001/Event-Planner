package com.eventplanner.event.dto;

import com.eventplanner.event.Event;
import com.eventplanner.event.EventType;
import com.eventplanner.event.EventVisibility;
import java.time.Instant;
import java.util.UUID;

public record EventResponse(
        UUID id,
        UUID hostUserId,
        String title,
        EventType type,
        String description,
        Instant startTime,
        Instant endTime,
        String locationName,
        Double latitude,
        Double longitude,
        String coverImageUrl,
        EventVisibility visibility,
        Instant createdAt,
        Instant updatedAt
) {
    public static EventResponse from(Event event) {
        return new EventResponse(
                event.getId(),
                event.getHost().getId(),
                event.getTitle(),
                event.getType(),
                event.getDescription(),
                event.getStartTime(),
                event.getEndTime(),
                event.getLocationName(),
                event.getLatitude(),
                event.getLongitude(),
                event.getCoverImageUrl(),
                event.getVisibility(),
                event.getCreatedAt(),
                event.getUpdatedAt()
        );
    }
}

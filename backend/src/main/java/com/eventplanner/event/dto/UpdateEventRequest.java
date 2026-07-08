package com.eventplanner.event.dto;

import com.eventplanner.event.EventType;
import com.eventplanner.event.EventVisibility;
import jakarta.validation.constraints.Size;
import java.time.Instant;

public record UpdateEventRequest(
        @Size(max = 180)
        String title,

        EventType type,

        String description,

        Instant startTime,

        Instant endTime,

        @Size(max = 240)
        String locationName,

        Double latitude,

        Double longitude,

        String coverImageUrl,

        EventVisibility visibility
) {
}

package com.eventplanner.event.dto;

import com.eventplanner.event.EventType;
import com.eventplanner.event.EventVisibility;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;
import java.time.Instant;

public record UpdateEventRequest(
        @Size(max = 180)
        String title,

        EventType type,

        @Size(max = 5000)
        String description,

        Instant startTime,

        Instant endTime,

        @Size(max = 240)
        String locationName,

        @DecimalMin("-90.0")
        @DecimalMax("90.0")
        Double latitude,

        @DecimalMin("-180.0")
        @DecimalMax("180.0")
        Double longitude,

        @Size(max = 1000)
        String coverImageUrl,

        EventVisibility visibility
) {
}

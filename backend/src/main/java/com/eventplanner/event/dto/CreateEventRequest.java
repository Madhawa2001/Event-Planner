package com.eventplanner.event.dto;

import com.eventplanner.event.EventType;
import com.eventplanner.event.EventVisibility;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;

public record CreateEventRequest(
        @NotBlank
        @Size(max = 180)
        String title,

        @NotNull
        EventType type,

        String description,

        @NotNull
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

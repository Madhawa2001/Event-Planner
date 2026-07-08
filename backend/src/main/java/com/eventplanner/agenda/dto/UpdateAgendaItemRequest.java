package com.eventplanner.agenda.dto;

import jakarta.validation.constraints.Size;
import java.time.Instant;

public record UpdateAgendaItemRequest(
        @Size(max = 200)
        String title,

        String description,

        Instant startTime,

        Instant endTime,

        Integer sortOrder
) {
}

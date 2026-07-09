package com.eventplanner.agenda.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.time.Instant;

public record CreateAgendaItemRequest(
        @NotBlank
        @Size(max = 200)
        String title,

        @Size(max = 2000)
        String description,

        Instant startTime,

        Instant endTime,

        @NotNull
        @PositiveOrZero
        Integer sortOrder
) {
}

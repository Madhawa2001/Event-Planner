package com.eventplanner.agenda.dto;

import com.eventplanner.agenda.AgendaItem;
import java.time.Instant;
import java.util.UUID;

public record AgendaItemResponse(
        UUID id,
        UUID eventId,
        String title,
        String description,
        Instant startTime,
        Instant endTime,
        int sortOrder,
        Instant createdAt,
        Instant updatedAt
) {
    public static AgendaItemResponse from(AgendaItem agendaItem) {
        return new AgendaItemResponse(
                agendaItem.getId(),
                agendaItem.getEvent().getId(),
                agendaItem.getTitle(),
                agendaItem.getDescription(),
                agendaItem.getStartTime(),
                agendaItem.getEndTime(),
                agendaItem.getSortOrder(),
                agendaItem.getCreatedAt(),
                agendaItem.getUpdatedAt()
        );
    }
}

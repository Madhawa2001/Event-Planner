package com.eventplanner.rsvp.dto;

import com.eventplanner.rsvp.Rsvp;
import com.eventplanner.rsvp.RsvpStatus;
import java.time.Instant;
import java.util.UUID;

public record RsvpResponse(
        UUID id,
        UUID eventId,
        UUID userId,
        RsvpStatus status,
        int plusOneCount,
        String mealPreference,
        String note,
        Instant respondedAt,
        Instant updatedAt
) {
    public static RsvpResponse from(Rsvp rsvp) {
        return new RsvpResponse(
                rsvp.getId(),
                rsvp.getEvent().getId(),
                rsvp.getUser().getId(),
                rsvp.getStatus(),
                rsvp.getPlusOneCount(),
                rsvp.getMealPreference(),
                rsvp.getNote(),
                rsvp.getRespondedAt(),
                rsvp.getUpdatedAt()
        );
    }
}

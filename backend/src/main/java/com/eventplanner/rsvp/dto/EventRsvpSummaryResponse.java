package com.eventplanner.rsvp.dto;

public record EventRsvpSummaryResponse(
        long totalParticipants,
        long goingCount,
        long maybeCount,
        long notGoingCount,
        long noResponseCount,
        long totalPlusOnes
) {
}

package com.eventplanner.participant;

public record ParticipantJoinResult(
        EventParticipant participant,
        boolean alreadyParticipant
) {
}

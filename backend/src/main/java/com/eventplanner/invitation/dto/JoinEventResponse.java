package com.eventplanner.invitation.dto;

import com.eventplanner.event.dto.EventResponse;
import com.eventplanner.participant.ParticipantRole;

public record JoinEventResponse(
        EventResponse event,
        ParticipantRole role,
        boolean alreadyJoined
) {
}

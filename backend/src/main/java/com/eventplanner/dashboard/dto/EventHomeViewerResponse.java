package com.eventplanner.dashboard.dto;

import com.eventplanner.participant.ParticipantRole;
import java.util.UUID;

public record EventHomeViewerResponse(
        UUID userId,
        ParticipantRole role,
        boolean host,
        boolean coHost,
        boolean checkedIn
) {
}

package com.eventplanner.invitation.dto;

import com.eventplanner.invitation.InvitationType;
import jakarta.validation.constraints.Min;
import java.time.Instant;

public record CreateInvitationRequest(
        InvitationType inviteType,

        Instant expiresAt,

        @Min(1)
        Integer maxUses
) {
}

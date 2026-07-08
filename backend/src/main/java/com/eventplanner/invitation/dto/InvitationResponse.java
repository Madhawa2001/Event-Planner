package com.eventplanner.invitation.dto;

import com.eventplanner.invitation.Invitation;
import com.eventplanner.invitation.InvitationType;
import java.time.Instant;
import java.util.UUID;

public record InvitationResponse(
        UUID id,
        UUID eventId,
        UUID createdBy,
        String inviteCode,
        InvitationType inviteType,
        Instant expiresAt,
        Integer maxUses,
        int usedCount,
        boolean active,
        Instant createdAt
) {
    public static InvitationResponse from(Invitation invitation) {
        return new InvitationResponse(
                invitation.getId(),
                invitation.getEvent().getId(),
                invitation.getCreatedBy().getId(),
                invitation.getInviteCode(),
                invitation.getInviteType(),
                invitation.getExpiresAt(),
                invitation.getMaxUses(),
                invitation.getUsedCount(),
                invitation.isActive(),
                invitation.getCreatedAt()
        );
    }
}

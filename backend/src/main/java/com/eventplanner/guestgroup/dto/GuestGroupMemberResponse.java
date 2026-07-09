package com.eventplanner.guestgroup.dto;

import com.eventplanner.guestgroup.GuestGroupMember;
import java.time.Instant;
import java.util.UUID;

public record GuestGroupMemberResponse(
        UUID id,
        UUID guestGroupId,
        UUID userId,
        UUID addedBy,
        Instant createdAt
) {
    public static GuestGroupMemberResponse from(GuestGroupMember member) {
        UUID addedBy = member.getAddedBy() == null ? null : member.getAddedBy().getId();
        return new GuestGroupMemberResponse(
                member.getId(),
                member.getGuestGroup().getId(),
                member.getUser().getId(),
                addedBy,
                member.getCreatedAt()
        );
    }
}

package com.eventplanner.guestgroup.dto;

import com.eventplanner.guestgroup.GuestGroup;
import java.time.Instant;
import java.util.UUID;

public record GuestGroupResponse(
        UUID id,
        UUID eventId,
        String name,
        String description,
        Instant createdAt,
        Instant updatedAt
) {
    public static GuestGroupResponse from(GuestGroup guestGroup) {
        return new GuestGroupResponse(
                guestGroup.getId(),
                guestGroup.getEvent().getId(),
                guestGroup.getName(),
                guestGroup.getDescription(),
                guestGroup.getCreatedAt(),
                guestGroup.getUpdatedAt()
        );
    }
}

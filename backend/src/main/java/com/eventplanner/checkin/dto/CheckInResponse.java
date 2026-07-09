package com.eventplanner.checkin.dto;

import com.eventplanner.checkin.CheckIn;
import com.eventplanner.checkin.CheckInMethod;
import java.time.Instant;
import java.util.UUID;

public record CheckInResponse(
        UUID id,
        UUID eventId,
        UUID userId,
        UUID checkedInBy,
        CheckInMethod method,
        Instant checkedInAt,
        String note
) {
    public static CheckInResponse from(CheckIn checkIn) {
        UUID checkedInBy = checkIn.getCheckedInBy() == null ? null : checkIn.getCheckedInBy().getId();
        return new CheckInResponse(
                checkIn.getId(),
                checkIn.getEvent().getId(),
                checkIn.getUser().getId(),
                checkedInBy,
                checkIn.getMethod(),
                checkIn.getCheckedInAt(),
                checkIn.getNote()
        );
    }
}

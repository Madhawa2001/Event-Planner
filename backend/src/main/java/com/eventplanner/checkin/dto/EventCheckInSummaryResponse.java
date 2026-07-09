package com.eventplanner.checkin.dto;

public record EventCheckInSummaryResponse(
        long totalParticipants,
        long checkedInCount,
        long notCheckedInCount
) {
}

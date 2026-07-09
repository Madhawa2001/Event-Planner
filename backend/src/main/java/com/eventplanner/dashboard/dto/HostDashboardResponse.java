package com.eventplanner.dashboard.dto;

import com.eventplanner.announcement.dto.AnnouncementResponse;
import com.eventplanner.checkin.dto.EventCheckInSummaryResponse;
import com.eventplanner.poll.dto.PollResponse;
import com.eventplanner.rsvp.dto.EventRsvpSummaryResponse;
import java.util.List;

public record HostDashboardResponse(
        DashboardEventResponse event,
        DashboardSettingsResponse settings,
        long totalParticipants,
        EventRsvpSummaryResponse rsvpSummary,
        EventCheckInSummaryResponse checkInSummary,
        List<AnnouncementResponse> recentAnnouncements,
        long photoCount,
        List<PollResponse> activePolls
) {
}

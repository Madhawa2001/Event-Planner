package com.eventplanner.dashboard.dto;

import com.eventplanner.agenda.dto.AgendaItemResponse;
import com.eventplanner.announcement.dto.AnnouncementResponse;
import com.eventplanner.media.dto.MediaResponse;
import com.eventplanner.poll.dto.PollResponse;
import com.eventplanner.rsvp.dto.RsvpResponse;
import java.util.List;

public record EventHomeResponse(
        DashboardEventResponse event,
        DashboardSettingsResponse settings,
        EventHomeViewerResponse viewer,
        AgendaItemResponse nextAgendaItem,
        List<AnnouncementResponse> latestAnnouncements,
        RsvpResponse myRsvp,
        List<MediaResponse> galleryPreview,
        PollResponse activePoll
) {
}

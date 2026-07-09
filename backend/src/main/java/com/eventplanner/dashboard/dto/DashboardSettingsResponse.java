package com.eventplanner.dashboard.dto;

import com.eventplanner.eventsettings.EventSettings;

public record DashboardSettingsResponse(
        boolean enableRsvp,
        boolean enableAgenda,
        boolean enableAnnouncements,
        boolean enablePhotoGallery,
        boolean enablePolls,
        boolean enableCheckIn,
        boolean allowGuestUploads,
        boolean showGuestList
) {
    public static DashboardSettingsResponse from(EventSettings settings) {
        return new DashboardSettingsResponse(
                settings.isEnableRsvp(),
                settings.isEnableAgenda(),
                settings.isEnableAnnouncements(),
                settings.isEnablePhotoGallery(),
                settings.isEnablePolls(),
                settings.isEnableCheckIn(),
                settings.isAllowGuestUploads(),
                settings.isShowGuestList()
        );
    }
}

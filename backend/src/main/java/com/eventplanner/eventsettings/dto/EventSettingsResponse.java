package com.eventplanner.eventsettings.dto;

import com.eventplanner.eventsettings.ApprovalPolicy;
import com.eventplanner.eventsettings.EventSettings;
import com.eventplanner.eventsettings.JoinPolicy;
import java.time.Instant;
import java.util.UUID;

public record EventSettingsResponse(
        UUID id,
        UUID eventId,
        JoinPolicy joinPolicy,
        ApprovalPolicy approvalPolicy,
        boolean allowGuestUploads,
        boolean allowGuestComments,
        boolean allowGuestInvites,
        boolean showGuestList,
        boolean enableRsvp,
        boolean enableAgenda,
        boolean enableAnnouncements,
        boolean enablePhotoGallery,
        boolean enablePhotoContest,
        boolean enablePolls,
        boolean enableSongRequests,
        boolean enableGuestbook,
        boolean enableCheckIn,
        boolean enableFeedbackForm,
        boolean enableDressCode,
        boolean enableGiftRegistry,
        boolean enableMealPreference,
        boolean enablePlusOne,
        Instant createdAt,
        Instant updatedAt
) {
    public static EventSettingsResponse from(EventSettings settings) {
        return new EventSettingsResponse(
                settings.getId(),
                settings.getEvent().getId(),
                settings.getJoinPolicy(),
                settings.getApprovalPolicy(),
                settings.isAllowGuestUploads(),
                settings.isAllowGuestComments(),
                settings.isAllowGuestInvites(),
                settings.isShowGuestList(),
                settings.isEnableRsvp(),
                settings.isEnableAgenda(),
                settings.isEnableAnnouncements(),
                settings.isEnablePhotoGallery(),
                settings.isEnablePhotoContest(),
                settings.isEnablePolls(),
                settings.isEnableSongRequests(),
                settings.isEnableGuestbook(),
                settings.isEnableCheckIn(),
                settings.isEnableFeedbackForm(),
                settings.isEnableDressCode(),
                settings.isEnableGiftRegistry(),
                settings.isEnableMealPreference(),
                settings.isEnablePlusOne(),
                settings.getCreatedAt(),
                settings.getUpdatedAt()
        );
    }
}

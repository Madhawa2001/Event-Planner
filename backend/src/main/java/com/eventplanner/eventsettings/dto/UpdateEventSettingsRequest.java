package com.eventplanner.eventsettings.dto;

import com.eventplanner.eventsettings.ApprovalPolicy;
import com.eventplanner.eventsettings.JoinPolicy;

public record UpdateEventSettingsRequest(
        JoinPolicy joinPolicy,
        ApprovalPolicy approvalPolicy,
        Boolean allowGuestUploads,
        Boolean allowGuestComments,
        Boolean allowGuestInvites,
        Boolean showGuestList,
        Boolean enableRsvp,
        Boolean enableAgenda,
        Boolean enableAnnouncements,
        Boolean enablePhotoGallery,
        Boolean enablePhotoContest,
        Boolean enablePolls,
        Boolean enableSongRequests,
        Boolean enableGuestbook,
        Boolean enableCheckIn,
        Boolean enableFeedbackForm,
        Boolean enableDressCode,
        Boolean enableGiftRegistry,
        Boolean enableMealPreference,
        Boolean enablePlusOne
) {
}

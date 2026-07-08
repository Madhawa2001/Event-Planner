package com.eventplanner.eventsettings;

import com.eventplanner.common.api.NotFoundException;
import com.eventplanner.event.Event;
import com.eventplanner.eventsettings.dto.UpdateEventSettingsRequest;
import com.eventplanner.participant.EventAccessService;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EventSettingsService {

    private final EventSettingsRepository eventSettingsRepository;
    private final EventAccessService eventAccessService;

    public EventSettingsService(
            EventSettingsRepository eventSettingsRepository,
            EventAccessService eventAccessService
    ) {
        this.eventSettingsRepository = eventSettingsRepository;
        this.eventAccessService = eventAccessService;
    }

    @Transactional
    public EventSettings createDefaultSettings(Event event) {
        if (eventSettingsRepository.existsByEvent_Id(event.getId())) {
            return getRequiredSettings(event.getId());
        }
        return eventSettingsRepository.save(EventSettings.fromPreset(event));
    }

    @Transactional(readOnly = true)
    public EventSettings getSettings(UUID eventId, String firebaseUid) {
        eventAccessService.requireParticipant(eventId, firebaseUid);
        return getRequiredSettings(eventId);
    }

    @Transactional
    public EventSettings updateSettings(UUID eventId, String firebaseUid, UpdateEventSettingsRequest request) {
        eventAccessService.requireHostOrCoHost(eventId, firebaseUid);
        EventSettings settings = getRequiredSettings(eventId);

        if (request.joinPolicy() != null) {
            settings.setJoinPolicy(request.joinPolicy());
        }
        if (request.approvalPolicy() != null) {
            settings.setApprovalPolicy(request.approvalPolicy());
        }
        if (request.allowGuestUploads() != null) {
            settings.setAllowGuestUploads(request.allowGuestUploads());
        }
        if (request.allowGuestComments() != null) {
            settings.setAllowGuestComments(request.allowGuestComments());
        }
        if (request.allowGuestInvites() != null) {
            settings.setAllowGuestInvites(request.allowGuestInvites());
        }
        if (request.showGuestList() != null) {
            settings.setShowGuestList(request.showGuestList());
        }
        if (request.enableRsvp() != null) {
            settings.setEnableRsvp(request.enableRsvp());
        }
        if (request.enableAgenda() != null) {
            settings.setEnableAgenda(request.enableAgenda());
        }
        if (request.enableAnnouncements() != null) {
            settings.setEnableAnnouncements(request.enableAnnouncements());
        }
        if (request.enablePhotoGallery() != null) {
            settings.setEnablePhotoGallery(request.enablePhotoGallery());
        }
        if (request.enablePhotoContest() != null) {
            settings.setEnablePhotoContest(request.enablePhotoContest());
        }
        if (request.enablePolls() != null) {
            settings.setEnablePolls(request.enablePolls());
        }
        if (request.enableSongRequests() != null) {
            settings.setEnableSongRequests(request.enableSongRequests());
        }
        if (request.enableGuestbook() != null) {
            settings.setEnableGuestbook(request.enableGuestbook());
        }
        if (request.enableCheckIn() != null) {
            settings.setEnableCheckIn(request.enableCheckIn());
        }
        if (request.enableFeedbackForm() != null) {
            settings.setEnableFeedbackForm(request.enableFeedbackForm());
        }
        if (request.enableDressCode() != null) {
            settings.setEnableDressCode(request.enableDressCode());
        }
        if (request.enableGiftRegistry() != null) {
            settings.setEnableGiftRegistry(request.enableGiftRegistry());
        }
        if (request.enableMealPreference() != null) {
            settings.setEnableMealPreference(request.enableMealPreference());
        }
        if (request.enablePlusOne() != null) {
            settings.setEnablePlusOne(request.enablePlusOne());
        }

        return settings;
    }

    private EventSettings getRequiredSettings(UUID eventId) {
        return eventSettingsRepository.findByEvent_Id(eventId)
                .orElseThrow(() -> new NotFoundException("Event settings not found"));
    }
}

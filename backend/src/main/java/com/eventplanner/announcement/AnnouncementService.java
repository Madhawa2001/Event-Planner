package com.eventplanner.announcement;

import com.eventplanner.announcement.dto.CreateAnnouncementRequest;
import com.eventplanner.announcement.dto.UpdateAnnouncementRequest;
import com.eventplanner.common.api.BadRequestException;
import com.eventplanner.common.api.NotFoundException;
import com.eventplanner.event.Event;
import com.eventplanner.event.EventRepository;
import com.eventplanner.eventsettings.EventSettings;
import com.eventplanner.eventsettings.EventSettingsRepository;
import com.eventplanner.participant.EventAccessService;
import com.eventplanner.user.User;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AnnouncementService {

    private final AnnouncementRepository announcementRepository;
    private final EventRepository eventRepository;
    private final EventSettingsRepository eventSettingsRepository;
    private final EventAccessService eventAccessService;

    public AnnouncementService(
            AnnouncementRepository announcementRepository,
            EventRepository eventRepository,
            EventSettingsRepository eventSettingsRepository,
            EventAccessService eventAccessService
    ) {
        this.announcementRepository = announcementRepository;
        this.eventRepository = eventRepository;
        this.eventSettingsRepository = eventSettingsRepository;
        this.eventAccessService = eventAccessService;
    }

    @Transactional
    public Announcement createAnnouncement(UUID eventId, String firebaseUid, CreateAnnouncementRequest request) {
        User creator = eventAccessService.requireHostOrCoHost(eventId, firebaseUid);
        requireAnnouncementsEnabled(eventId);

        Event event = getRequiredEvent(eventId);
        Announcement announcement = new Announcement(
                event,
                creator,
                request.title(),
                request.message(),
                request.priority(),
                Boolean.TRUE.equals(request.pinned())
        );

        return announcementRepository.save(announcement);
    }

    @Transactional(readOnly = true)
    public List<Announcement> listAnnouncements(UUID eventId, String firebaseUid) {
        eventAccessService.requireParticipant(eventId, firebaseUid);
        return announcementRepository.findByEventIdOrdered(eventId);
    }

    @Transactional(readOnly = true)
    public Announcement getAnnouncement(UUID announcementId, String firebaseUid) {
        Announcement announcement = getRequiredAnnouncement(announcementId);
        eventAccessService.requireParticipant(announcement.getEvent().getId(), firebaseUid);
        return announcement;
    }

    @Transactional
    public Announcement updateAnnouncement(UUID announcementId, String firebaseUid, UpdateAnnouncementRequest request) {
        Announcement announcement = getRequiredAnnouncement(announcementId);
        eventAccessService.requireHostOrCoHost(announcement.getEvent().getId(), firebaseUid);

        if (request.title() != null) {
            announcement.setTitle(request.title());
        }
        if (request.message() != null) {
            announcement.setMessage(request.message());
        }
        if (request.priority() != null) {
            announcement.setPriority(request.priority());
        }
        if (request.pinned() != null) {
            announcement.setPinned(request.pinned());
        }

        return announcement;
    }

    @Transactional
    public void deleteAnnouncement(UUID announcementId, String firebaseUid) {
        Announcement announcement = getRequiredAnnouncement(announcementId);
        eventAccessService.requireHostOrCoHost(announcement.getEvent().getId(), firebaseUid);
        announcementRepository.delete(announcement);
    }

    private Event getRequiredEvent(UUID eventId) {
        return eventRepository.findWithHostById(eventId)
                .orElseThrow(() -> new NotFoundException("Event not found"));
    }

    private Announcement getRequiredAnnouncement(UUID announcementId) {
        return announcementRepository.findWithEventById(announcementId)
                .orElseThrow(() -> new NotFoundException("Announcement not found"));
    }

    private void requireAnnouncementsEnabled(UUID eventId) {
        EventSettings settings = eventSettingsRepository.findByEvent_Id(eventId)
                .orElseThrow(() -> new NotFoundException("Event settings not found"));
        if (!settings.isEnableAnnouncements()) {
            throw new BadRequestException("Announcements are disabled for this event");
        }
    }
}

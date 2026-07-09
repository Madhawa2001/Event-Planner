package com.eventplanner.event;

import com.eventplanner.common.api.ForbiddenException;
import com.eventplanner.common.api.NotFoundException;
import com.eventplanner.event.dto.CreateEventRequest;
import com.eventplanner.event.dto.UpdateEventRequest;
import com.eventplanner.eventsettings.EventSettingsService;
import com.eventplanner.participant.EventAccessService;
import com.eventplanner.participant.EventParticipantService;
import com.eventplanner.user.User;
import com.eventplanner.user.UserService;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EventService {

    private final EventRepository eventRepository;
    private final UserService userService;
    private final EventParticipantService eventParticipantService;
    private final EventAccessService eventAccessService;
    private final EventSettingsService eventSettingsService;

    public EventService(
            EventRepository eventRepository,
            UserService userService,
            EventParticipantService eventParticipantService,
            EventAccessService eventAccessService,
            EventSettingsService eventSettingsService
    ) {
        this.eventRepository = eventRepository;
        this.userService = userService;
        this.eventParticipantService = eventParticipantService;
        this.eventAccessService = eventAccessService;
        this.eventSettingsService = eventSettingsService;
    }

    @Transactional
    public Event createEvent(String firebaseUid, CreateEventRequest request) {
        User host = userService.getRequiredUser(firebaseUid);
        Event event = new Event(
                host,
                request.title(),
                request.type(),
                request.description(),
                request.startTime(),
                request.endTime(),
                request.locationName(),
                request.latitude(),
                request.longitude(),
                request.coverImageUrl(),
                request.visibility() == null ? EventVisibility.PRIVATE_INVITE_ONLY : request.visibility()
        );

        Event savedEvent = eventRepository.save(event);
        eventParticipantService.createHostParticipant(savedEvent, host);
        eventSettingsService.createDefaultSettings(savedEvent);
        return savedEvent;
    }

    @Transactional(readOnly = true)
    public Event getEventForParticipant(UUID eventId, String firebaseUid) {
        Event event = getRequiredEvent(eventId);
        eventAccessService.requireParticipant(eventId, firebaseUid);
        return event;
    }

    @Transactional(readOnly = true)
    public List<Event> listMyEvents(String firebaseUid) {
        return eventParticipantService.listParticipations(firebaseUid).stream()
                .map(participant -> participant.getEvent())
                .toList();
    }

    @Transactional
    public Event updateEvent(UUID eventId, String firebaseUid, UpdateEventRequest request) {
        User user = userService.getRequiredUser(firebaseUid);
        Event event = getRequiredEvent(eventId);
        requireHost(event, user);

        if (request.title() != null) {
            event.setTitle(request.title());
        }
        if (request.type() != null) {
            event.setType(request.type());
        }
        if (request.description() != null) {
            event.setDescription(request.description());
        }
        if (request.startTime() != null) {
            event.setStartTime(request.startTime());
        }
        if (request.endTime() != null) {
            event.setEndTime(request.endTime());
        }
        if (request.locationName() != null) {
            event.setLocationName(request.locationName());
        }
        if (request.latitude() != null) {
            event.setLatitude(request.latitude());
        }
        if (request.longitude() != null) {
            event.setLongitude(request.longitude());
        }
        if (request.coverImageUrl() != null) {
            event.setCoverImageUrl(request.coverImageUrl());
        }
        if (request.visibility() != null) {
            event.setVisibility(request.visibility());
        }

        return event;
    }

    @Transactional
    public void deleteEvent(UUID eventId, String firebaseUid) {
        User user = userService.getRequiredUser(firebaseUid);
        Event event = getRequiredEvent(eventId);
        requireHost(event, user);
        eventRepository.delete(event);
    }

    private Event getRequiredEvent(UUID eventId) {
        return eventRepository.findWithHostById(eventId)
                .orElseThrow(() -> new NotFoundException("Event not found"));
    }

    private void requireHost(Event event, User user) {
        if (!event.getHost().getId().equals(user.getId())) {
            throw new ForbiddenException("Only the event host can manage this event");
        }
    }
}

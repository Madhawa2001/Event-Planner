package com.eventplanner.rsvp;

import com.eventplanner.common.api.BadRequestException;
import com.eventplanner.common.api.NotFoundException;
import com.eventplanner.event.Event;
import com.eventplanner.event.EventRepository;
import com.eventplanner.eventsettings.EventSettings;
import com.eventplanner.eventsettings.EventSettingsRepository;
import com.eventplanner.participant.EventAccessService;
import com.eventplanner.participant.EventParticipantRepository;
import com.eventplanner.rsvp.dto.CreateOrUpdateRsvpRequest;
import com.eventplanner.rsvp.dto.EventRsvpSummaryResponse;
import com.eventplanner.user.User;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RsvpService {

    private final RsvpRepository rsvpRepository;
    private final EventRepository eventRepository;
    private final EventSettingsRepository eventSettingsRepository;
    private final EventParticipantRepository eventParticipantRepository;
    private final EventAccessService eventAccessService;

    public RsvpService(
            RsvpRepository rsvpRepository,
            EventRepository eventRepository,
            EventSettingsRepository eventSettingsRepository,
            EventParticipantRepository eventParticipantRepository,
            EventAccessService eventAccessService
    ) {
        this.rsvpRepository = rsvpRepository;
        this.eventRepository = eventRepository;
        this.eventSettingsRepository = eventSettingsRepository;
        this.eventParticipantRepository = eventParticipantRepository;
        this.eventAccessService = eventAccessService;
    }

    @Transactional
    public Rsvp createOrUpdateRsvp(UUID eventId, String firebaseUid, CreateOrUpdateRsvpRequest request) {
        User user = eventAccessService.requireParticipant(eventId, firebaseUid);
        EventSettings settings = getRequiredSettings(eventId);
        validateSubmissionSettings(settings, request);

        Event event = getRequiredEvent(eventId);
        String mealPreference = settings.isEnableMealPreference() ? request.mealPreference() : null;
        int plusOneCount = request.plusOneCount() == null ? 0 : request.plusOneCount();

        return rsvpRepository.findByEvent_IdAndUser_Id(eventId, user.getId())
                .map(rsvp -> {
                    rsvp.setStatus(request.status());
                    rsvp.setPlusOneCount(plusOneCount);
                    rsvp.setMealPreference(mealPreference);
                    rsvp.setNote(request.note());
                    return rsvp;
                })
                .orElseGet(() -> rsvpRepository.save(new Rsvp(
                        event,
                        user,
                        request.status(),
                        plusOneCount,
                        mealPreference,
                        request.note()
                )));
    }

    @Transactional(readOnly = true)
    public Rsvp getMyRsvp(UUID eventId, String firebaseUid) {
        User user = eventAccessService.requireParticipant(eventId, firebaseUid);
        return rsvpRepository.findByEvent_IdAndUser_Id(eventId, user.getId())
                .orElseThrow(() -> new NotFoundException("RSVP not found"));
    }

    @Transactional(readOnly = true)
    public List<Rsvp> listEventRsvps(UUID eventId, String firebaseUid) {
        eventAccessService.requireHostOrCoHost(eventId, firebaseUid);
        return rsvpRepository.findByEvent_IdOrderByUpdatedAtDesc(eventId);
    }

    @Transactional(readOnly = true)
    public EventRsvpSummaryResponse getSummary(UUID eventId, String firebaseUid) {
        eventAccessService.requireHostOrCoHost(eventId, firebaseUid);

        long totalParticipants = eventParticipantRepository.countByEvent_Id(eventId);
        List<Rsvp> rsvps = rsvpRepository.findByEvent_IdOrderByUpdatedAtDesc(eventId);
        long goingCount = countByStatus(rsvps, RsvpStatus.GOING);
        long maybeCount = countByStatus(rsvps, RsvpStatus.MAYBE);
        long notGoingCount = countByStatus(rsvps, RsvpStatus.NOT_GOING);
        long totalPlusOnes = rsvps.stream()
                .mapToLong(Rsvp::getPlusOneCount)
                .sum();

        return new EventRsvpSummaryResponse(
                totalParticipants,
                goingCount,
                maybeCount,
                notGoingCount,
                totalParticipants - rsvps.size(),
                totalPlusOnes
        );
    }

    private Event getRequiredEvent(UUID eventId) {
        return eventRepository.findWithHostById(eventId)
                .orElseThrow(() -> new NotFoundException("Event not found"));
    }

    private EventSettings getRequiredSettings(UUID eventId) {
        return eventSettingsRepository.findByEvent_Id(eventId)
                .orElseThrow(() -> new NotFoundException("Event settings not found"));
    }

    private void validateSubmissionSettings(EventSettings settings, CreateOrUpdateRsvpRequest request) {
        if (!settings.isEnableRsvp()) {
            throw new BadRequestException("RSVP is disabled for this event");
        }
        int plusOneCount = request.plusOneCount() == null ? 0 : request.plusOneCount();
        if (!settings.isEnablePlusOne() && plusOneCount > 0) {
            throw new BadRequestException("Plus-one responses are disabled for this event");
        }
    }

    private long countByStatus(List<Rsvp> rsvps, RsvpStatus status) {
        return rsvps.stream()
                .filter(rsvp -> rsvp.getStatus() == status)
                .count();
    }
}

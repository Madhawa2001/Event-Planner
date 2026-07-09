package com.eventplanner.checkin;

import com.eventplanner.checkin.dto.CheckInRequest;
import com.eventplanner.checkin.dto.EventCheckInSummaryResponse;
import com.eventplanner.common.api.BadRequestException;
import com.eventplanner.common.api.NotFoundException;
import com.eventplanner.event.Event;
import com.eventplanner.event.EventRepository;
import com.eventplanner.eventsettings.EventSettings;
import com.eventplanner.eventsettings.EventSettingsRepository;
import com.eventplanner.participant.EventAccessService;
import com.eventplanner.participant.EventParticipant;
import com.eventplanner.participant.EventParticipantRepository;
import com.eventplanner.user.User;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CheckInService {

    private final CheckInRepository checkInRepository;
    private final EventRepository eventRepository;
    private final EventSettingsRepository eventSettingsRepository;
    private final EventParticipantRepository eventParticipantRepository;
    private final EventAccessService eventAccessService;

    public CheckInService(
            CheckInRepository checkInRepository,
            EventRepository eventRepository,
            EventSettingsRepository eventSettingsRepository,
            EventParticipantRepository eventParticipantRepository,
            EventAccessService eventAccessService
    ) {
        this.checkInRepository = checkInRepository;
        this.eventRepository = eventRepository;
        this.eventSettingsRepository = eventSettingsRepository;
        this.eventParticipantRepository = eventParticipantRepository;
        this.eventAccessService = eventAccessService;
    }

    @Transactional
    public CheckIn selfCheckIn(UUID eventId, String firebaseUid, CheckInRequest request) {
        User user = eventAccessService.requireParticipant(eventId, firebaseUid);
        requireCheckInEnabled(eventId);

        return checkInRepository.findByEvent_IdAndUser_Id(eventId, user.getId())
                .orElseGet(() -> checkInRepository.save(new CheckIn(
                        getRequiredEvent(eventId),
                        user,
                        user,
                        CheckInMethod.SELF,
                        request.note()
                )));
    }

    @Transactional
    public CheckIn hostCheckIn(UUID eventId, UUID userId, String firebaseUid, CheckInRequest request) {
        User checkedInBy = eventAccessService.requireHostOrCoHost(eventId, firebaseUid);
        requireCheckInEnabled(eventId);
        User targetUser = getParticipantUser(eventId, userId);

        return checkInRepository.findByEvent_IdAndUser_Id(eventId, userId)
                .orElseGet(() -> checkInRepository.save(new CheckIn(
                        getRequiredEvent(eventId),
                        targetUser,
                        checkedInBy,
                        CheckInMethod.HOST,
                        request.note()
                )));
    }

    @Transactional(readOnly = true)
    public CheckIn getMyCheckIn(UUID eventId, String firebaseUid) {
        User user = eventAccessService.requireParticipant(eventId, firebaseUid);
        return checkInRepository.findByEvent_IdAndUser_Id(eventId, user.getId())
                .orElseThrow(() -> new NotFoundException("Check-in not found"));
    }

    @Transactional(readOnly = true)
    public List<CheckIn> listEventCheckIns(UUID eventId, String firebaseUid) {
        eventAccessService.requireHostOrCoHost(eventId, firebaseUid);
        return checkInRepository.findByEvent_IdOrderByCheckedInAtDesc(eventId);
    }

    @Transactional(readOnly = true)
    public EventCheckInSummaryResponse getSummary(UUID eventId, String firebaseUid) {
        eventAccessService.requireHostOrCoHost(eventId, firebaseUid);
        long totalParticipants = eventParticipantRepository.countByEvent_Id(eventId);
        long checkedInCount = checkInRepository.countByEvent_Id(eventId);
        return new EventCheckInSummaryResponse(
                totalParticipants,
                checkedInCount,
                totalParticipants - checkedInCount
        );
    }

    private Event getRequiredEvent(UUID eventId) {
        return eventRepository.findWithHostById(eventId)
                .orElseThrow(() -> new NotFoundException("Event not found"));
    }

    private User getParticipantUser(UUID eventId, UUID userId) {
        return eventParticipantRepository.findByEvent_IdAndUser_Id(eventId, userId)
                .map(EventParticipant::getUser)
                .orElseThrow(() -> new NotFoundException("Event participant not found"));
    }

    private void requireCheckInEnabled(UUID eventId) {
        EventSettings settings = eventSettingsRepository.findByEvent_Id(eventId)
                .orElseThrow(() -> new NotFoundException("Event settings not found"));
        if (!settings.isEnableCheckIn()) {
            throw new BadRequestException("Check-in is disabled for this event");
        }
    }
}

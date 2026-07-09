package com.eventplanner.dashboard;

import com.eventplanner.agenda.AgendaItem;
import com.eventplanner.agenda.AgendaItemRepository;
import com.eventplanner.agenda.dto.AgendaItemResponse;
import com.eventplanner.announcement.AnnouncementService;
import com.eventplanner.announcement.dto.AnnouncementResponse;
import com.eventplanner.checkin.CheckInRepository;
import com.eventplanner.checkin.dto.EventCheckInSummaryResponse;
import com.eventplanner.common.api.NotFoundException;
import com.eventplanner.dashboard.dto.DashboardEventResponse;
import com.eventplanner.dashboard.dto.DashboardSettingsResponse;
import com.eventplanner.dashboard.dto.EventHomeResponse;
import com.eventplanner.dashboard.dto.EventHomeViewerResponse;
import com.eventplanner.dashboard.dto.HostDashboardResponse;
import com.eventplanner.event.Event;
import com.eventplanner.event.EventRepository;
import com.eventplanner.eventsettings.EventSettings;
import com.eventplanner.eventsettings.EventSettingsRepository;
import com.eventplanner.media.MediaRepository;
import com.eventplanner.media.MediaStatus;
import com.eventplanner.media.dto.MediaResponse;
import com.eventplanner.participant.EventAccessService;
import com.eventplanner.participant.EventParticipant;
import com.eventplanner.participant.EventParticipantRepository;
import com.eventplanner.participant.ParticipantRole;
import com.eventplanner.poll.Poll;
import com.eventplanner.poll.PollRepository;
import com.eventplanner.poll.PollStatus;
import com.eventplanner.poll.dto.PollResponse;
import com.eventplanner.rsvp.Rsvp;
import com.eventplanner.rsvp.RsvpRepository;
import com.eventplanner.rsvp.RsvpService;
import com.eventplanner.rsvp.dto.EventRsvpSummaryResponse;
import com.eventplanner.rsvp.dto.RsvpResponse;
import com.eventplanner.user.User;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EventDashboardService {

    private static final int LATEST_ANNOUNCEMENT_LIMIT = 3;
    private static final int GALLERY_PREVIEW_LIMIT = 6;
    private static final int ACTIVE_POLLS_LIMIT = 3;

    private final EventRepository eventRepository;
    private final EventSettingsRepository eventSettingsRepository;
    private final EventParticipantRepository eventParticipantRepository;
    private final AgendaItemRepository agendaItemRepository;
    private final AnnouncementService announcementService;
    private final RsvpRepository rsvpRepository;
    private final RsvpService rsvpService;
    private final CheckInRepository checkInRepository;
    private final MediaRepository mediaRepository;
    private final PollRepository pollRepository;
    private final EventAccessService eventAccessService;

    public EventDashboardService(
            EventRepository eventRepository,
            EventSettingsRepository eventSettingsRepository,
            EventParticipantRepository eventParticipantRepository,
            AgendaItemRepository agendaItemRepository,
            AnnouncementService announcementService,
            RsvpRepository rsvpRepository,
            RsvpService rsvpService,
            CheckInRepository checkInRepository,
            MediaRepository mediaRepository,
            PollRepository pollRepository,
            EventAccessService eventAccessService
    ) {
        this.eventRepository = eventRepository;
        this.eventSettingsRepository = eventSettingsRepository;
        this.eventParticipantRepository = eventParticipantRepository;
        this.agendaItemRepository = agendaItemRepository;
        this.announcementService = announcementService;
        this.rsvpRepository = rsvpRepository;
        this.rsvpService = rsvpService;
        this.checkInRepository = checkInRepository;
        this.mediaRepository = mediaRepository;
        this.pollRepository = pollRepository;
        this.eventAccessService = eventAccessService;
    }

    @Transactional(readOnly = true)
    public EventHomeResponse getEventHome(UUID eventId, String firebaseUid) {
        User viewer = eventAccessService.requireParticipant(eventId, firebaseUid);
        EventParticipant participant = eventParticipantRepository.findByEvent_IdAndUser_Id(eventId, viewer.getId())
                .orElseThrow(() -> new NotFoundException("Event participant not found"));
        Event event = getRequiredEvent(eventId);
        EventSettings settings = getRequiredSettings(eventId);

        return new EventHomeResponse(
                DashboardEventResponse.from(event),
                DashboardSettingsResponse.from(settings),
                buildViewer(eventId, viewer, participant),
                findNextAgendaItem(eventId),
                announcementService.listAnnouncements(eventId, firebaseUid).stream()
                        .limit(LATEST_ANNOUNCEMENT_LIMIT)
                        .map(AnnouncementResponse::from)
                        .toList(),
                findMyRsvp(eventId, viewer.getId()),
                mediaRepository.findByEvent_IdAndStatusOrderByCreatedAtDesc(eventId, MediaStatus.ACTIVE).stream()
                        .limit(GALLERY_PREVIEW_LIMIT)
                        .map(MediaResponse::from)
                        .toList(),
                findActivePolls(eventId).stream()
                        .findFirst()
                        .map(PollResponse::from)
                        .orElse(null)
        );
    }

    @Transactional(readOnly = true)
    public HostDashboardResponse getHostDashboard(UUID eventId, String firebaseUid) {
        eventAccessService.requireHostOrCoHost(eventId, firebaseUid);
        Event event = getRequiredEvent(eventId);
        EventSettings settings = getRequiredSettings(eventId);
        EventRsvpSummaryResponse rsvpSummary = rsvpService.getSummary(eventId, firebaseUid);
        long totalParticipants = eventParticipantRepository.countByEvent_Id(eventId);
        long checkedInCount = checkInRepository.countByEvent_Id(eventId);

        return new HostDashboardResponse(
                DashboardEventResponse.from(event),
                DashboardSettingsResponse.from(settings),
                totalParticipants,
                rsvpSummary,
                new EventCheckInSummaryResponse(totalParticipants, checkedInCount, totalParticipants - checkedInCount),
                announcementService.listAnnouncements(eventId, firebaseUid).stream()
                        .limit(LATEST_ANNOUNCEMENT_LIMIT)
                        .map(AnnouncementResponse::from)
                        .toList(),
                mediaRepository.findByEvent_IdAndStatusOrderByCreatedAtDesc(eventId, MediaStatus.ACTIVE).size(),
                findActivePolls(eventId).stream()
                        .limit(ACTIVE_POLLS_LIMIT)
                        .map(PollResponse::from)
                        .toList()
        );
    }

    private EventHomeViewerResponse buildViewer(UUID eventId, User viewer, EventParticipant participant) {
        boolean checkedIn = checkInRepository.findByEvent_IdAndUser_Id(eventId, viewer.getId()).isPresent();
        boolean host = participant.getRole() == ParticipantRole.HOST;
        boolean coHost = participant.getRole() == ParticipantRole.CO_HOST;
        return new EventHomeViewerResponse(viewer.getId(), participant.getRole(), host, coHost, checkedIn);
    }

    private AgendaItemResponse findNextAgendaItem(UUID eventId) {
        Instant now = Instant.now();
        return agendaItemRepository.findByEventIdOrdered(eventId).stream()
                .filter(agendaItem -> isUpcomingOrUnscheduled(agendaItem, now))
                .findFirst()
                .map(AgendaItemResponse::from)
                .orElse(null);
    }

    private boolean isUpcomingOrUnscheduled(AgendaItem agendaItem, Instant now) {
        return agendaItem.getStartTime() == null || !agendaItem.getStartTime().isBefore(now);
    }

    private RsvpResponse findMyRsvp(UUID eventId, UUID userId) {
        return rsvpRepository.findByEvent_IdAndUser_Id(eventId, userId)
                .map(RsvpResponse::from)
                .orElse(null);
    }

    private List<Poll> findActivePolls(UUID eventId) {
        Instant now = Instant.now();
        return pollRepository.findByEvent_IdOrderByCreatedAtDesc(eventId).stream()
                .filter(poll -> poll.getStatus() == PollStatus.OPEN)
                .filter(poll -> poll.getClosesAt() == null || poll.getClosesAt().isAfter(now))
                .toList();
    }

    private Event getRequiredEvent(UUID eventId) {
        return eventRepository.findWithHostById(eventId)
                .orElseThrow(() -> new NotFoundException("Event not found"));
    }

    private EventSettings getRequiredSettings(UUID eventId) {
        return eventSettingsRepository.findByEvent_Id(eventId)
                .orElseThrow(() -> new NotFoundException("Event settings not found"));
    }
}

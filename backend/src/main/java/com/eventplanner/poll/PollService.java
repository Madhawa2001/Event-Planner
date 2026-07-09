package com.eventplanner.poll;

import com.eventplanner.common.api.BadRequestException;
import com.eventplanner.common.api.NotFoundException;
import com.eventplanner.event.Event;
import com.eventplanner.event.EventRepository;
import com.eventplanner.eventsettings.EventSettings;
import com.eventplanner.eventsettings.EventSettingsRepository;
import com.eventplanner.notification.DeviceToken;
import com.eventplanner.notification.DeviceTokenRepository;
import com.eventplanner.notification.Notification;
import com.eventplanner.notification.NotificationRepository;
import com.eventplanner.notification.NotificationType;
import com.eventplanner.notification.PushNotificationSender;
import com.eventplanner.participant.EventAccessService;
import com.eventplanner.participant.EventParticipant;
import com.eventplanner.participant.EventParticipantRepository;
import com.eventplanner.poll.dto.CreatePollRequest;
import com.eventplanner.poll.dto.PollOptionRequest;
import com.eventplanner.poll.dto.PollOptionResultResponse;
import com.eventplanner.poll.dto.PollResultsResponse;
import com.eventplanner.poll.dto.UpdatePollRequest;
import com.eventplanner.poll.dto.VotePollRequest;
import com.eventplanner.user.User;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PollService {

    private static final int MIN_OPTIONS = 2;
    private static final int MAX_OPTIONS = 10;

    private final PollRepository pollRepository;
    private final PollOptionRepository pollOptionRepository;
    private final PollVoteRepository pollVoteRepository;
    private final EventRepository eventRepository;
    private final EventSettingsRepository eventSettingsRepository;
    private final EventParticipantRepository eventParticipantRepository;
    private final EventAccessService eventAccessService;
    private final NotificationRepository notificationRepository;
    private final DeviceTokenRepository deviceTokenRepository;
    private final PushNotificationSender pushNotificationSender;

    public PollService(
            PollRepository pollRepository,
            PollOptionRepository pollOptionRepository,
            PollVoteRepository pollVoteRepository,
            EventRepository eventRepository,
            EventSettingsRepository eventSettingsRepository,
            EventParticipantRepository eventParticipantRepository,
            EventAccessService eventAccessService,
            NotificationRepository notificationRepository,
            DeviceTokenRepository deviceTokenRepository,
            PushNotificationSender pushNotificationSender
    ) {
        this.pollRepository = pollRepository;
        this.pollOptionRepository = pollOptionRepository;
        this.pollVoteRepository = pollVoteRepository;
        this.eventRepository = eventRepository;
        this.eventSettingsRepository = eventSettingsRepository;
        this.eventParticipantRepository = eventParticipantRepository;
        this.eventAccessService = eventAccessService;
        this.notificationRepository = notificationRepository;
        this.deviceTokenRepository = deviceTokenRepository;
        this.pushNotificationSender = pushNotificationSender;
    }

    @Transactional
    public Poll createPoll(UUID eventId, String firebaseUid, CreatePollRequest request) {
        User creator = eventAccessService.requireHostOrCoHost(eventId, firebaseUid);
        requirePollsEnabled(eventId);
        validateOptions(request.options());
        validateClosesAt(request.status(), request.closesAt());

        Event event = eventRepository.findWithHostById(eventId)
                .orElseThrow(() -> new NotFoundException("Event not found"));
        Poll poll = new Poll(
                event,
                creator,
                request.question(),
                request.description(),
                request.status(),
                Boolean.TRUE.equals(request.allowMultipleChoices()),
                request.anonymousResults() == null || request.anonymousResults(),
                request.closesAt()
        );
        for (int index = 0; index < request.options().size(); index++) {
            PollOptionRequest option = request.options().get(index);
            poll.addOption(new PollOption(
                    poll,
                    option.optionText(),
                    option.sortOrder() == null ? index : option.sortOrder()
            ));
        }
        Poll savedPoll = pollRepository.save(poll);
        if (savedPoll.getStatus() == PollStatus.OPEN) {
            notifyParticipants(savedPoll);
        }
        return savedPoll;
    }

    @Transactional(readOnly = true)
    public List<Poll> listPolls(UUID eventId, String firebaseUid) {
        eventAccessService.requireParticipant(eventId, firebaseUid);
        return pollRepository.findByEvent_IdOrderByCreatedAtDesc(eventId);
    }

    @Transactional(readOnly = true)
    public Poll getPoll(UUID pollId, String firebaseUid) {
        Poll poll = getRequiredPoll(pollId);
        eventAccessService.requireParticipant(poll.getEvent().getId(), firebaseUid);
        return poll;
    }

    @Transactional
    public Poll updatePoll(UUID pollId, String firebaseUid, UpdatePollRequest request) {
        Poll poll = getRequiredPoll(pollId);
        eventAccessService.requireHostOrCoHost(poll.getEvent().getId(), firebaseUid);
        PollStatus nextStatus = request.status() == null ? poll.getStatus() : request.status();
        Instant nextClosesAt = request.closesAt() == null ? poll.getClosesAt() : request.closesAt();
        validateClosesAt(nextStatus, nextClosesAt);

        if (request.question() != null) {
            poll.setQuestion(request.question());
        }
        if (request.description() != null) {
            poll.setDescription(request.description());
        }
        if (request.status() != null) {
            poll.setStatus(request.status());
        }
        if (request.allowMultipleChoices() != null) {
            poll.setAllowMultipleChoices(request.allowMultipleChoices());
        }
        if (request.anonymousResults() != null) {
            poll.setAnonymousResults(request.anonymousResults());
        }
        if (request.closesAt() != null) {
            poll.setClosesAt(request.closesAt());
        }
        return poll;
    }

    @Transactional
    public void deletePoll(UUID pollId, String firebaseUid) {
        Poll poll = getRequiredPoll(pollId);
        eventAccessService.requireHostOrCoHost(poll.getEvent().getId(), firebaseUid);
        pollRepository.delete(poll);
    }

    @Transactional
    public Poll vote(UUID pollId, String firebaseUid, VotePollRequest request) {
        Poll poll = getRequiredPoll(pollId);
        User user = eventAccessService.requireParticipant(poll.getEvent().getId(), firebaseUid);
        requireVotingOpen(poll);

        Set<UUID> requestedOptionIds = new HashSet<>(request.optionIds());
        if (requestedOptionIds.isEmpty()) {
            throw new BadRequestException("At least one option must be selected");
        }
        if (!poll.isAllowMultipleChoices() && requestedOptionIds.size() > 1) {
            throw new BadRequestException("This poll only allows one option");
        }

        Map<UUID, PollOption> optionsById = poll.getOptions().stream()
                .collect(Collectors.toMap(PollOption::getId, option -> option));
        for (UUID optionId : requestedOptionIds) {
            if (!optionsById.containsKey(optionId)) {
                throw new BadRequestException("Poll option does not belong to this poll");
            }
        }

        if (!poll.isAllowMultipleChoices()) {
            pollVoteRepository.deleteByPoll_IdAndUser_Id(pollId, user.getId());
        } else {
            pollVoteRepository.deleteByPoll_IdAndUser_IdAndOption_IdNotIn(pollId, user.getId(), requestedOptionIds);
        }

        for (UUID optionId : requestedOptionIds) {
            if (!pollVoteRepository.existsByPoll_IdAndOption_IdAndUser_Id(pollId, optionId, user.getId())) {
                pollVoteRepository.save(new PollVote(poll, optionsById.get(optionId), user));
            }
        }
        return poll;
    }

    @Transactional(readOnly = true)
    public PollResultsResponse getResults(UUID pollId, String firebaseUid) {
        Poll poll = getRequiredPoll(pollId);
        eventAccessService.requireParticipant(poll.getEvent().getId(), firebaseUid);
        List<PollOption> options = pollOptionRepository.findByPoll_IdOrderBySortOrderAscCreatedAtAsc(pollId);
        long totalVotes = pollVoteRepository.countByPoll_Id(pollId);
        List<PollOptionResultResponse> optionResults = options.stream()
                .map(option -> {
                    long voteCount = pollVoteRepository.countByOption_Id(option.getId());
                    double percentage = totalVotes == 0 ? 0.0 : (voteCount * 100.0) / totalVotes;
                    return new PollOptionResultResponse(
                            option.getId(),
                            option.getOptionText(),
                            option.getSortOrder(),
                            voteCount,
                            percentage
                    );
                })
                .toList();
        return new PollResultsResponse(pollId, totalVotes, optionResults);
    }

    private Poll getRequiredPoll(UUID pollId) {
        return pollRepository.findWithOptionsById(pollId)
                .orElseThrow(() -> new NotFoundException("Poll not found"));
    }

    private void requirePollsEnabled(UUID eventId) {
        EventSettings settings = eventSettingsRepository.findByEvent_Id(eventId)
                .orElseThrow(() -> new NotFoundException("Event settings not found"));
        if (!settings.isEnablePolls()) {
            throw new BadRequestException("Polls are disabled for this event");
        }
    }

    private void validateOptions(List<PollOptionRequest> options) {
        if (options == null || options.size() < MIN_OPTIONS) {
            throw new BadRequestException("Poll must have at least two options");
        }
        if (options.size() > MAX_OPTIONS) {
            throw new BadRequestException("Poll cannot have more than ten options");
        }
    }

    private void validateClosesAt(PollStatus status, Instant closesAt) {
        if (status == PollStatus.OPEN && closesAt != null && !closesAt.isAfter(Instant.now())) {
            throw new BadRequestException("Poll close time must be in the future");
        }
    }

    private void requireVotingOpen(Poll poll) {
        if (poll.getStatus() != PollStatus.OPEN) {
            throw new BadRequestException("Poll is not open for voting");
        }
        if (poll.getClosesAt() != null && !poll.getClosesAt().isAfter(Instant.now())) {
            throw new BadRequestException("Poll is closed");
        }
    }

    private void notifyParticipants(Poll poll) {
        for (EventParticipant participant : eventParticipantRepository.findByEvent_Id(poll.getEvent().getId())) {
            Notification notification = notificationRepository.save(new Notification(
                    poll.getEvent(),
                    participant.getUser(),
                    "New poll",
                    poll.getQuestion(),
                    NotificationType.GENERAL
            ));
            for (DeviceToken token : deviceTokenRepository.findByUser_IdAndActiveTrue(participant.getUser().getId())) {
                pushNotificationSender.send(token, notification);
            }
        }
    }
}

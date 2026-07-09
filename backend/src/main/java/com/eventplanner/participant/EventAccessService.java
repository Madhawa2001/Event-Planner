package com.eventplanner.participant;

import com.eventplanner.common.api.ForbiddenException;
import com.eventplanner.user.User;
import com.eventplanner.user.UserService;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EventAccessService {

    private static final Set<ParticipantRole> MANAGER_ROLES = Set.of(ParticipantRole.HOST, ParticipantRole.CO_HOST);

    private final EventParticipantRepository eventParticipantRepository;
    private final UserService userService;

    public EventAccessService(EventParticipantRepository eventParticipantRepository, UserService userService) {
        this.eventParticipantRepository = eventParticipantRepository;
        this.userService = userService;
    }

    @Transactional(readOnly = true)
    public boolean isParticipant(UUID eventId, UUID userId) {
        return eventParticipantRepository.findByEvent_IdAndUser_Id(eventId, userId).isPresent();
    }

    @Transactional(readOnly = true)
    public boolean isHostOrCoHost(UUID eventId, UUID userId) {
        return eventParticipantRepository.findByEvent_IdAndUser_Id(eventId, userId)
                .map(participant -> MANAGER_ROLES.contains(participant.getRole()))
                .orElse(false);
    }

    @Transactional(readOnly = true)
    public User requireParticipant(UUID eventId, String firebaseUid) {
        User user = userService.getRequiredUser(firebaseUid);
        if (!isParticipant(eventId, user.getId())) {
            throw new ForbiddenException("Only event participants can access this event");
        }
        return user;
    }

    @Transactional(readOnly = true)
    public User requireHostOrCoHost(UUID eventId, String firebaseUid) {
        User user = userService.getRequiredUser(firebaseUid);
        if (!isHostOrCoHost(eventId, user.getId())) {
            throw new ForbiddenException("Only event hosts and co-hosts can manage this event");
        }
        return user;
    }
}

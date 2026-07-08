package com.eventplanner.participant;

import com.eventplanner.event.Event;
import com.eventplanner.user.User;
import com.eventplanner.user.UserService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EventParticipantService {

    private static final String ACTIVE_STATUS = "ACTIVE";

    private final EventParticipantRepository eventParticipantRepository;
    private final UserService userService;

    public EventParticipantService(EventParticipantRepository eventParticipantRepository, UserService userService) {
        this.eventParticipantRepository = eventParticipantRepository;
        this.userService = userService;
    }

    @Transactional
    public EventParticipant createHostParticipant(Event event, User user) {
        return eventParticipantRepository.findByEvent_IdAndUser_Id(event.getId(), user.getId())
                .orElseGet(() -> eventParticipantRepository.save(new EventParticipant(
                        event,
                        user,
                        ParticipantRole.HOST,
                        ACTIVE_STATUS
                )));
    }

    @Transactional
    public ParticipantJoinResult createGuestParticipant(Event event, String firebaseUid) {
        User user = userService.getRequiredUser(firebaseUid);
        return eventParticipantRepository.findByEvent_IdAndUser_Id(event.getId(), user.getId())
                .map(participant -> new ParticipantJoinResult(participant, true))
                .orElseGet(() -> new ParticipantJoinResult(
                        eventParticipantRepository.save(new EventParticipant(
                                event,
                                user,
                                ParticipantRole.GUEST,
                                ACTIVE_STATUS
                        )),
                        false
                ));
    }

    @Transactional(readOnly = true)
    public List<EventParticipant> listParticipations(String firebaseUid) {
        User user = userService.getRequiredUser(firebaseUid);
        return eventParticipantRepository.findByUser_IdOrderByEvent_StartTimeAsc(user.getId());
    }
}

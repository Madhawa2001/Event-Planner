package com.eventplanner.participant;

import com.eventplanner.event.Event;
import com.eventplanner.user.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EventParticipantService {

    private static final String ACTIVE_STATUS = "ACTIVE";

    private final EventParticipantRepository eventParticipantRepository;

    public EventParticipantService(EventParticipantRepository eventParticipantRepository) {
        this.eventParticipantRepository = eventParticipantRepository;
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
}

package com.eventplanner.agenda;

import com.eventplanner.agenda.dto.CreateAgendaItemRequest;
import com.eventplanner.agenda.dto.UpdateAgendaItemRequest;
import com.eventplanner.common.api.BadRequestException;
import com.eventplanner.common.api.NotFoundException;
import com.eventplanner.event.Event;
import com.eventplanner.event.EventRepository;
import com.eventplanner.participant.EventAccessService;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AgendaService {

    private final AgendaItemRepository agendaItemRepository;
    private final EventRepository eventRepository;
    private final EventAccessService eventAccessService;

    public AgendaService(
            AgendaItemRepository agendaItemRepository,
            EventRepository eventRepository,
            EventAccessService eventAccessService
    ) {
        this.agendaItemRepository = agendaItemRepository;
        this.eventRepository = eventRepository;
        this.eventAccessService = eventAccessService;
    }

    @Transactional
    public AgendaItem createAgendaItem(UUID eventId, String firebaseUid, CreateAgendaItemRequest request) {
        eventAccessService.requireHostOrCoHost(eventId, firebaseUid);
        validateTimeRange(request.startTime(), request.endTime());

        Event event = getRequiredEvent(eventId);
        AgendaItem agendaItem = new AgendaItem(
                event,
                request.title(),
                request.description(),
                request.startTime(),
                request.endTime(),
                request.sortOrder()
        );

        return agendaItemRepository.save(agendaItem);
    }

    @Transactional(readOnly = true)
    public List<AgendaItem> listAgenda(UUID eventId, String firebaseUid) {
        eventAccessService.requireParticipant(eventId, firebaseUid);
        return agendaItemRepository.findByEventIdOrdered(eventId);
    }

    @Transactional(readOnly = true)
    public AgendaItem getAgendaItem(UUID agendaItemId, String firebaseUid) {
        AgendaItem agendaItem = getRequiredAgendaItem(agendaItemId);
        eventAccessService.requireParticipant(agendaItem.getEvent().getId(), firebaseUid);
        return agendaItem;
    }

    @Transactional
    public AgendaItem updateAgendaItem(UUID agendaItemId, String firebaseUid, UpdateAgendaItemRequest request) {
        AgendaItem agendaItem = getRequiredAgendaItem(agendaItemId);
        eventAccessService.requireHostOrCoHost(agendaItem.getEvent().getId(), firebaseUid);

        Instant nextStartTime = request.startTime() == null ? agendaItem.getStartTime() : request.startTime();
        Instant nextEndTime = request.endTime() == null ? agendaItem.getEndTime() : request.endTime();
        validateTimeRange(nextStartTime, nextEndTime);

        if (request.title() != null) {
            agendaItem.setTitle(request.title());
        }
        if (request.description() != null) {
            agendaItem.setDescription(request.description());
        }
        if (request.startTime() != null) {
            agendaItem.setStartTime(request.startTime());
        }
        if (request.endTime() != null) {
            agendaItem.setEndTime(request.endTime());
        }
        if (request.sortOrder() != null) {
            agendaItem.setSortOrder(request.sortOrder());
        }

        return agendaItem;
    }

    @Transactional
    public void deleteAgendaItem(UUID agendaItemId, String firebaseUid) {
        AgendaItem agendaItem = getRequiredAgendaItem(agendaItemId);
        eventAccessService.requireHostOrCoHost(agendaItem.getEvent().getId(), firebaseUid);
        agendaItemRepository.delete(agendaItem);
    }

    private Event getRequiredEvent(UUID eventId) {
        return eventRepository.findWithHostById(eventId)
                .orElseThrow(() -> new NotFoundException("Event not found"));
    }

    private AgendaItem getRequiredAgendaItem(UUID agendaItemId) {
        return agendaItemRepository.findWithEventById(agendaItemId)
                .orElseThrow(() -> new NotFoundException("Agenda item not found"));
    }

    private void validateTimeRange(Instant startTime, Instant endTime) {
        if (startTime != null && endTime != null && endTime.isBefore(startTime)) {
            throw new BadRequestException("Agenda item end time must be after start time");
        }
    }
}

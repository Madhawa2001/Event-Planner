package com.eventplanner.guestgroup;

import com.eventplanner.common.api.BadRequestException;
import com.eventplanner.common.api.ForbiddenException;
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
public class GuestGroupService {

    private final GuestGroupRepository guestGroupRepository;
    private final GuestGroupMemberRepository guestGroupMemberRepository;
    private final EventRepository eventRepository;
    private final EventSettingsRepository eventSettingsRepository;
    private final EventParticipantRepository eventParticipantRepository;
    private final EventAccessService eventAccessService;

    public GuestGroupService(
            GuestGroupRepository guestGroupRepository,
            GuestGroupMemberRepository guestGroupMemberRepository,
            EventRepository eventRepository,
            EventSettingsRepository eventSettingsRepository,
            EventParticipantRepository eventParticipantRepository,
            EventAccessService eventAccessService
    ) {
        this.guestGroupRepository = guestGroupRepository;
        this.guestGroupMemberRepository = guestGroupMemberRepository;
        this.eventRepository = eventRepository;
        this.eventSettingsRepository = eventSettingsRepository;
        this.eventParticipantRepository = eventParticipantRepository;
        this.eventAccessService = eventAccessService;
    }

    @Transactional
    public GuestGroup createGroup(UUID eventId, String firebaseUid, String name, String description) {
        User creator = eventAccessService.requireHostOrCoHost(eventId, firebaseUid);
        Event event = eventRepository.findWithHostById(eventId)
                .orElseThrow(() -> new NotFoundException("Event not found"));
        requireUniqueName(eventId, name, null);
        return guestGroupRepository.save(new GuestGroup(event, creator, name, description));
    }

    @Transactional(readOnly = true)
    public List<GuestGroup> listGroups(UUID eventId, String firebaseUid) {
        User user = eventAccessService.requireParticipant(eventId, firebaseUid);
        if (!eventAccessService.isHostOrCoHost(eventId, user.getId())) {
            EventSettings settings = eventSettingsRepository.findByEvent_Id(eventId)
                    .orElseThrow(() -> new NotFoundException("Event settings not found"));
            if (!settings.isShowGuestList()) {
                throw new ForbiddenException("Guest list is hidden for this event");
            }
        }
        return guestGroupRepository.findByEvent_IdOrderByNameAsc(eventId);
    }

    @Transactional(readOnly = true)
    public GuestGroup getGroup(UUID groupId, String firebaseUid) {
        GuestGroup group = getRequiredGroup(groupId);
        User user = eventAccessService.requireParticipant(group.getEvent().getId(), firebaseUid);
        if (!eventAccessService.isHostOrCoHost(group.getEvent().getId(), user.getId())) {
            EventSettings settings = eventSettingsRepository.findByEvent_Id(group.getEvent().getId())
                    .orElseThrow(() -> new NotFoundException("Event settings not found"));
            if (!settings.isShowGuestList()) {
                throw new ForbiddenException("Guest list is hidden for this event");
            }
        }
        return group;
    }

    @Transactional
    public GuestGroup updateGroup(UUID groupId, String firebaseUid, String name, String description) {
        GuestGroup group = getRequiredGroup(groupId);
        eventAccessService.requireHostOrCoHost(group.getEvent().getId(), firebaseUid);
        if (name != null) {
            requireUniqueName(group.getEvent().getId(), name, group.getId());
            group.setName(name);
        }
        if (description != null) {
            group.setDescription(description);
        }
        return group;
    }

    @Transactional
    public void deleteGroup(UUID groupId, String firebaseUid) {
        GuestGroup group = getRequiredGroup(groupId);
        eventAccessService.requireHostOrCoHost(group.getEvent().getId(), firebaseUid);
        guestGroupRepository.delete(group);
    }

    @Transactional
    public GuestGroupMember addMember(UUID guestGroupId, UUID userId, String firebaseUid) {
        GuestGroup guestGroup = getRequiredGroup(guestGroupId);
        User addedBy = eventAccessService.requireHostOrCoHost(guestGroup.getEvent().getId(), firebaseUid);
        User user = eventParticipantRepository.findByEvent_IdAndUser_Id(guestGroup.getEvent().getId(), userId)
                .map(EventParticipant::getUser)
                .orElseThrow(() -> new NotFoundException("Event participant not found"));

        return guestGroupMemberRepository.findByGuestGroup_IdAndUser_Id(guestGroupId, userId)
                .orElseGet(() -> guestGroupMemberRepository.save(new GuestGroupMember(guestGroup, user, addedBy)));
    }

    @Transactional
    public void removeMember(UUID guestGroupId, UUID userId, String firebaseUid) {
        GuestGroup guestGroup = getRequiredGroup(guestGroupId);
        eventAccessService.requireHostOrCoHost(guestGroup.getEvent().getId(), firebaseUid);
        guestGroupMemberRepository.findByGuestGroup_IdAndUser_Id(guestGroupId, userId)
                .ifPresent(guestGroupMemberRepository::delete);
    }

    private GuestGroup getRequiredGroup(UUID guestGroupId) {
        return guestGroupRepository.findWithEventById(guestGroupId)
                .orElseThrow(() -> new NotFoundException("Guest group not found"));
    }

    private void requireUniqueName(UUID eventId, String name, UUID currentGroupId) {
        if (!guestGroupRepository.existsByEvent_IdAndNameIgnoreCase(eventId, name)) {
            return;
        }
        if (currentGroupId != null) {
            GuestGroup currentGroup = getRequiredGroup(currentGroupId);
            if (currentGroup.getName().equalsIgnoreCase(name)) {
                return;
            }
        }
        throw new BadRequestException("Guest group name already exists for this event");
    }
}

package com.eventplanner.announcement;

import com.eventplanner.announcement.dto.CreateAnnouncementRequest;
import com.eventplanner.announcement.dto.UpdateAnnouncementRequest;
import com.eventplanner.common.api.BadRequestException;
import com.eventplanner.common.api.ForbiddenException;
import com.eventplanner.common.api.NotFoundException;
import com.eventplanner.event.Event;
import com.eventplanner.event.EventRepository;
import com.eventplanner.eventsettings.EventSettings;
import com.eventplanner.eventsettings.EventSettingsRepository;
import com.eventplanner.guestgroup.GuestGroup;
import com.eventplanner.guestgroup.GuestGroupMember;
import com.eventplanner.guestgroup.GuestGroupMemberRepository;
import com.eventplanner.guestgroup.GuestGroupRepository;
import com.eventplanner.notification.DeviceToken;
import com.eventplanner.notification.DeviceTokenRepository;
import com.eventplanner.notification.Notification;
import com.eventplanner.notification.NotificationRepository;
import com.eventplanner.notification.NotificationType;
import com.eventplanner.notification.PushNotificationSender;
import com.eventplanner.participant.EventAccessService;
import com.eventplanner.participant.EventParticipant;
import com.eventplanner.participant.EventParticipantRepository;
import com.eventplanner.participant.ParticipantRole;
import com.eventplanner.user.User;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AnnouncementService {

    private final AnnouncementRepository announcementRepository;
    private final EventRepository eventRepository;
    private final EventSettingsRepository eventSettingsRepository;
    private final EventAccessService eventAccessService;
    private final EventParticipantRepository eventParticipantRepository;
    private final GuestGroupRepository guestGroupRepository;
    private final GuestGroupMemberRepository guestGroupMemberRepository;
    private final NotificationRepository notificationRepository;
    private final DeviceTokenRepository deviceTokenRepository;
    private final PushNotificationSender pushNotificationSender;

    public AnnouncementService(
            AnnouncementRepository announcementRepository,
            EventRepository eventRepository,
            EventSettingsRepository eventSettingsRepository,
            EventAccessService eventAccessService,
            EventParticipantRepository eventParticipantRepository,
            GuestGroupRepository guestGroupRepository,
            GuestGroupMemberRepository guestGroupMemberRepository,
            NotificationRepository notificationRepository,
            DeviceTokenRepository deviceTokenRepository,
            PushNotificationSender pushNotificationSender
    ) {
        this.announcementRepository = announcementRepository;
        this.eventRepository = eventRepository;
        this.eventSettingsRepository = eventSettingsRepository;
        this.eventAccessService = eventAccessService;
        this.eventParticipantRepository = eventParticipantRepository;
        this.guestGroupRepository = guestGroupRepository;
        this.guestGroupMemberRepository = guestGroupMemberRepository;
        this.notificationRepository = notificationRepository;
        this.deviceTokenRepository = deviceTokenRepository;
        this.pushNotificationSender = pushNotificationSender;
    }

    @Transactional
    public Announcement createAnnouncement(UUID eventId, String firebaseUid, CreateAnnouncementRequest request) {
        User creator = eventAccessService.requireHostOrCoHost(eventId, firebaseUid);
        requireAnnouncementsEnabled(eventId);

        Event event = getRequiredEvent(eventId);
        AnnouncementTarget target = resolveTarget(eventId, request.targetType(), request.targetGroupId());
        Announcement announcement = new Announcement(
                event,
                creator,
                request.title(),
                request.message(),
                request.priority(),
                Boolean.TRUE.equals(request.pinned()),
                target.targetType(),
                target.targetGroup()
        );

        Announcement savedAnnouncement = announcementRepository.save(announcement);
        notifyAudience(savedAnnouncement);
        return savedAnnouncement;
    }

    @Transactional(readOnly = true)
    public List<Announcement> listAnnouncements(UUID eventId, String firebaseUid) {
        User user = eventAccessService.requireParticipant(eventId, firebaseUid);
        return announcementRepository.findByEventIdOrdered(eventId)
                .stream()
                .filter(announcement -> canViewAnnouncement(announcement, user))
                .toList();
    }

    @Transactional(readOnly = true)
    public Announcement getAnnouncement(UUID announcementId, String firebaseUid) {
        Announcement announcement = getRequiredAnnouncement(announcementId);
        User user = eventAccessService.requireParticipant(announcement.getEvent().getId(), firebaseUid);
        if (!canViewAnnouncement(announcement, user)) {
            throw new ForbiddenException("Announcement is not visible to this participant");
        }
        return announcement;
    }

    @Transactional
    public Announcement updateAnnouncement(UUID announcementId, String firebaseUid, UpdateAnnouncementRequest request) {
        Announcement announcement = getRequiredAnnouncement(announcementId);
        eventAccessService.requireHostOrCoHost(announcement.getEvent().getId(), firebaseUid);

        if (request.title() != null) {
            announcement.setTitle(request.title());
        }
        if (request.message() != null) {
            announcement.setMessage(request.message());
        }
        if (request.priority() != null) {
            announcement.setPriority(request.priority());
        }
        if (request.pinned() != null) {
            announcement.setPinned(request.pinned());
        }
        if (request.targetType() != null || request.targetGroupId() != null) {
            AnnouncementTarget target = resolveTarget(
                    announcement.getEvent().getId(),
                    request.targetType() == null ? announcement.getTargetType() : request.targetType(),
                    request.targetGroupId()
            );
            announcement.setTargetType(target.targetType());
            announcement.setTargetGroup(target.targetGroup());
        }

        return announcement;
    }

    @Transactional
    public void deleteAnnouncement(UUID announcementId, String firebaseUid) {
        Announcement announcement = getRequiredAnnouncement(announcementId);
        eventAccessService.requireHostOrCoHost(announcement.getEvent().getId(), firebaseUid);
        announcementRepository.delete(announcement);
    }

    private Event getRequiredEvent(UUID eventId) {
        return eventRepository.findWithHostById(eventId)
                .orElseThrow(() -> new NotFoundException("Event not found"));
    }

    private Announcement getRequiredAnnouncement(UUID announcementId) {
        return announcementRepository.findWithEventById(announcementId)
                .orElseThrow(() -> new NotFoundException("Announcement not found"));
    }

    private void requireAnnouncementsEnabled(UUID eventId) {
        EventSettings settings = eventSettingsRepository.findByEvent_Id(eventId)
                .orElseThrow(() -> new NotFoundException("Event settings not found"));
        if (!settings.isEnableAnnouncements()) {
            throw new BadRequestException("Announcements are disabled for this event");
        }
    }

    private AnnouncementTarget resolveTarget(
            UUID eventId,
            AnnouncementTargetType targetType,
            UUID targetGroupId
    ) {
        AnnouncementTargetType resolvedType = targetType == null ? AnnouncementTargetType.ALL : targetType;
        if (resolvedType == AnnouncementTargetType.GUEST_GROUP) {
            if (targetGroupId == null) {
                throw new BadRequestException("targetGroupId is required for guest group announcements");
            }
            GuestGroup guestGroup = guestGroupRepository.findWithEventById(targetGroupId)
                    .orElseThrow(() -> new NotFoundException("Guest group not found"));
            if (!guestGroup.getEvent().getId().equals(eventId)) {
                throw new BadRequestException("Guest group must belong to the same event");
            }
            return new AnnouncementTarget(resolvedType, guestGroup);
        }
        if (targetGroupId != null) {
            throw new BadRequestException("targetGroupId is only allowed for guest group announcements");
        }
        return new AnnouncementTarget(resolvedType, null);
    }

    private boolean canViewAnnouncement(Announcement announcement, User user) {
        UUID eventId = announcement.getEvent().getId();
        if (eventAccessService.isHostOrCoHost(eventId, user.getId())) {
            return true;
        }
        if (announcement.getTargetType() == AnnouncementTargetType.ALL) {
            return true;
        }
        if (announcement.getTargetType() == AnnouncementTargetType.GUEST_GROUP
                && announcement.getTargetGroup() != null) {
            return guestGroupMemberRepository.existsByGuestGroup_IdAndUser_Id(
                    announcement.getTargetGroup().getId(),
                    user.getId()
            );
        }
        return false;
    }

    private void notifyAudience(Announcement announcement) {
        for (User user : resolveAudience(announcement)) {
            Notification notification = notificationRepository.save(new Notification(
                    announcement.getEvent(),
                    user,
                    announcement.getTitle() == null ? "Event announcement" : announcement.getTitle(),
                    announcement.getMessage(),
                    NotificationType.ANNOUNCEMENT
            ));
            List<DeviceToken> tokens = deviceTokenRepository.findByUser_IdAndActiveTrue(user.getId());
            for (DeviceToken token : tokens) {
                pushNotificationSender.send(token, notification);
            }
        }
    }

    private List<User> resolveAudience(Announcement announcement) {
        Map<UUID, User> audience = new LinkedHashMap<>();
        if (announcement.getTargetType() == AnnouncementTargetType.ALL) {
            for (EventParticipant participant : eventParticipantRepository.findByEvent_Id(announcement.getEvent().getId())) {
                audience.put(participant.getUser().getId(), participant.getUser());
            }
            return List.copyOf(audience.values());
        }

        if (announcement.getTargetType() == AnnouncementTargetType.GUEST_GROUP
                && announcement.getTargetGroup() != null) {
            for (GuestGroupMember member : guestGroupMemberRepository.findByGuestGroup_Id(announcement.getTargetGroup().getId())) {
                audience.put(member.getUser().getId(), member.getUser());
            }
        }

        for (EventParticipant participant : eventParticipantRepository.findByEvent_Id(announcement.getEvent().getId())) {
            if (participant.getRole() == ParticipantRole.HOST || participant.getRole() == ParticipantRole.CO_HOST) {
                audience.put(participant.getUser().getId(), participant.getUser());
            }
        }
        return List.copyOf(audience.values());
    }

    private record AnnouncementTarget(
            AnnouncementTargetType targetType,
            GuestGroup targetGroup
    ) {
    }
}

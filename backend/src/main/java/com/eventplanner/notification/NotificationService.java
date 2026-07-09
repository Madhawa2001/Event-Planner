package com.eventplanner.notification;

import com.eventplanner.common.api.ForbiddenException;
import com.eventplanner.common.api.NotFoundException;
import com.eventplanner.event.Event;
import com.eventplanner.event.EventRepository;
import com.eventplanner.notification.dto.RegisterDeviceTokenRequest;
import com.eventplanner.notification.dto.SendEventNotificationRequest;
import com.eventplanner.participant.EventAccessService;
import com.eventplanner.participant.EventParticipant;
import com.eventplanner.participant.EventParticipantRepository;
import com.eventplanner.user.User;
import com.eventplanner.user.UserService;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationService {

    private final DeviceTokenRepository deviceTokenRepository;
    private final NotificationRepository notificationRepository;
    private final EventRepository eventRepository;
    private final EventParticipantRepository eventParticipantRepository;
    private final EventAccessService eventAccessService;
    private final UserService userService;
    private final PushNotificationSender pushNotificationSender;

    public NotificationService(
            DeviceTokenRepository deviceTokenRepository,
            NotificationRepository notificationRepository,
            EventRepository eventRepository,
            EventParticipantRepository eventParticipantRepository,
            EventAccessService eventAccessService,
            UserService userService,
            PushNotificationSender pushNotificationSender
    ) {
        this.deviceTokenRepository = deviceTokenRepository;
        this.notificationRepository = notificationRepository;
        this.eventRepository = eventRepository;
        this.eventParticipantRepository = eventParticipantRepository;
        this.eventAccessService = eventAccessService;
        this.userService = userService;
        this.pushNotificationSender = pushNotificationSender;
    }

    @Transactional
    public DeviceToken registerDeviceToken(String firebaseUid, RegisterDeviceTokenRequest request) {
        User user = userService.getRequiredUser(firebaseUid);
        return deviceTokenRepository.findByUser_IdAndToken(user.getId(), request.token())
                .map(deviceToken -> {
                    deviceToken.setPlatform(request.platform());
                    deviceToken.setActive(true);
                    return deviceToken;
                })
                .orElseGet(() -> deviceTokenRepository.save(new DeviceToken(
                        user,
                        request.platform(),
                        request.token()
                )));
    }

    @Transactional
    public void deleteDeviceToken(UUID tokenId, String firebaseUid) {
        User user = userService.getRequiredUser(firebaseUid);
        DeviceToken deviceToken = deviceTokenRepository.findById(tokenId)
                .orElseThrow(() -> new NotFoundException("Device token not found"));
        if (!deviceToken.getUser().getId().equals(user.getId())) {
            throw new ForbiddenException("Only the device token owner can delete this token");
        }
        deviceToken.setActive(false);
    }

    @Transactional(readOnly = true)
    public List<Notification> listMyNotifications(String firebaseUid) {
        User user = userService.getRequiredUser(firebaseUid);
        return notificationRepository.findByUser_IdOrderByCreatedAtDesc(user.getId());
    }

    @Transactional
    public Notification markRead(UUID notificationId, String firebaseUid) {
        User user = userService.getRequiredUser(firebaseUid);
        Notification notification = notificationRepository.findWithUserById(notificationId)
                .orElseThrow(() -> new NotFoundException("Notification not found"));
        if (!notification.getUser().getId().equals(user.getId())) {
            throw new ForbiddenException("Only the notification owner can mark it as read");
        }
        notification.markRead();
        return notification;
    }

    @Transactional
    public List<Notification> sendEventNotification(
            UUID eventId,
            String firebaseUid,
            SendEventNotificationRequest request
    ) {
        eventAccessService.requireHostOrCoHost(eventId, firebaseUid);
        Event event = eventRepository.findWithHostById(eventId)
                .orElseThrow(() -> new NotFoundException("Event not found"));

        List<EventParticipant> participants = eventParticipantRepository.findByEvent_Id(eventId);
        List<Notification> notifications = new ArrayList<>();
        for (EventParticipant participant : participants) {
            Notification notification = notificationRepository.save(new Notification(
                    event,
                    participant.getUser(),
                    request.title(),
                    request.message(),
                    request.notificationType()
            ));
            notifications.add(notification);

            List<DeviceToken> tokens = deviceTokenRepository.findByUser_IdAndActiveTrue(participant.getUser().getId());
            for (DeviceToken token : tokens) {
                pushNotificationSender.send(token, notification);
            }
        }
        return notifications;
    }
}

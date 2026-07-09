package com.eventplanner.notification.dto;

import com.eventplanner.notification.Notification;
import com.eventplanner.notification.NotificationType;
import java.time.Instant;
import java.util.UUID;

public record NotificationResponse(
        UUID id,
        UUID eventId,
        UUID userId,
        String title,
        String message,
        NotificationType notificationType,
        Instant readAt,
        Instant createdAt
) {
    public static NotificationResponse from(Notification notification) {
        UUID eventId = notification.getEvent() == null ? null : notification.getEvent().getId();
        return new NotificationResponse(
                notification.getId(),
                eventId,
                notification.getUser().getId(),
                notification.getTitle(),
                notification.getMessage(),
                notification.getNotificationType(),
                notification.getReadAt(),
                notification.getCreatedAt()
        );
    }
}

package com.eventplanner.notification.dto;

import com.eventplanner.notification.DeviceToken;
import com.eventplanner.notification.NotificationPlatform;
import java.time.Instant;
import java.util.UUID;

public record DeviceTokenResponse(
        UUID id,
        UUID userId,
        NotificationPlatform platform,
        String token,
        boolean active,
        Instant createdAt,
        Instant updatedAt
) {
    public static DeviceTokenResponse from(DeviceToken deviceToken) {
        return new DeviceTokenResponse(
                deviceToken.getId(),
                deviceToken.getUser().getId(),
                deviceToken.getPlatform(),
                deviceToken.getToken(),
                deviceToken.isActive(),
                deviceToken.getCreatedAt(),
                deviceToken.getUpdatedAt()
        );
    }
}

package com.eventplanner.notification.dto;

import com.eventplanner.notification.NotificationPlatform;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RegisterDeviceTokenRequest(
        @NotNull
        NotificationPlatform platform,

        @NotBlank
        String token
) {
}

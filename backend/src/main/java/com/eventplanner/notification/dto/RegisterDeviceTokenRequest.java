package com.eventplanner.notification.dto;

import com.eventplanner.notification.NotificationPlatform;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegisterDeviceTokenRequest(
        @NotNull
        NotificationPlatform platform,

        @NotBlank
        @Size(max = 4096)
        String token
) {
}

package com.eventplanner.notification;

import com.eventplanner.notification.dto.DeviceTokenResponse;
import com.eventplanner.notification.dto.NotificationResponse;
import com.eventplanner.notification.dto.RegisterDeviceTokenRequest;
import com.eventplanner.notification.dto.SendEventNotificationRequest;
import com.eventplanner.security.CurrentUserPrincipal;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@Tag(name = "Notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @PostMapping("/device-tokens")
    @ResponseStatus(HttpStatus.CREATED)
    public DeviceTokenResponse registerDeviceToken(
            @AuthenticationPrincipal CurrentUserPrincipal principal,
            @Valid @RequestBody RegisterDeviceTokenRequest request
    ) {
        return DeviceTokenResponse.from(notificationService.registerDeviceToken(principal.getUsername(), request));
    }

    @DeleteMapping("/device-tokens/{tokenId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteDeviceToken(
            @AuthenticationPrincipal CurrentUserPrincipal principal,
            @PathVariable UUID tokenId
    ) {
        notificationService.deleteDeviceToken(tokenId, principal.getUsername());
    }

    @GetMapping("/notifications/my")
    public List<NotificationResponse> listMyNotifications(
            @AuthenticationPrincipal CurrentUserPrincipal principal
    ) {
        return notificationService.listMyNotifications(principal.getUsername()).stream()
                .map(NotificationResponse::from)
                .toList();
    }

    @PostMapping("/notifications/{notificationId}/read")
    public NotificationResponse markRead(
            @AuthenticationPrincipal CurrentUserPrincipal principal,
            @PathVariable UUID notificationId
    ) {
        return NotificationResponse.from(notificationService.markRead(notificationId, principal.getUsername()));
    }

    @PostMapping("/events/{eventId}/notifications")
    @ResponseStatus(HttpStatus.CREATED)
    public List<NotificationResponse> sendEventNotification(
            @AuthenticationPrincipal CurrentUserPrincipal principal,
            @PathVariable UUID eventId,
            @Valid @RequestBody SendEventNotificationRequest request
    ) {
        return notificationService.sendEventNotification(eventId, principal.getUsername(), request).stream()
                .map(NotificationResponse::from)
                .toList();
    }
}

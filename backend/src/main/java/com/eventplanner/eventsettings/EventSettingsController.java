package com.eventplanner.eventsettings;

import com.eventplanner.eventsettings.dto.EventSettingsResponse;
import com.eventplanner.eventsettings.dto.UpdateEventSettingsRequest;
import com.eventplanner.security.CurrentUserPrincipal;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/events/{eventId}/settings")
@Tag(name = "Events")
public class EventSettingsController {

    private final EventSettingsService eventSettingsService;

    public EventSettingsController(EventSettingsService eventSettingsService) {
        this.eventSettingsService = eventSettingsService;
    }

    @GetMapping
    public EventSettingsResponse getSettings(
            @AuthenticationPrincipal CurrentUserPrincipal principal,
            @PathVariable UUID eventId
    ) {
        return EventSettingsResponse.from(eventSettingsService.getSettings(eventId, principal.getUsername()));
    }

    @PutMapping
    public EventSettingsResponse updateSettings(
            @AuthenticationPrincipal CurrentUserPrincipal principal,
            @PathVariable UUID eventId,
            @Valid @RequestBody UpdateEventSettingsRequest request
    ) {
        return EventSettingsResponse.from(eventSettingsService.updateSettings(eventId, principal.getUsername(), request));
    }
}

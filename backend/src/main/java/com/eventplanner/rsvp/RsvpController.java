package com.eventplanner.rsvp;

import com.eventplanner.rsvp.dto.CreateOrUpdateRsvpRequest;
import com.eventplanner.rsvp.dto.EventRsvpSummaryResponse;
import com.eventplanner.rsvp.dto.RsvpResponse;
import com.eventplanner.security.CurrentUserPrincipal;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/events/{eventId}")
@Tag(name = "RSVP")
public class RsvpController {

    private final RsvpService rsvpService;

    public RsvpController(RsvpService rsvpService) {
        this.rsvpService = rsvpService;
    }

    @PostMapping("/rsvp")
    public RsvpResponse createOrUpdateRsvp(
            @AuthenticationPrincipal CurrentUserPrincipal principal,
            @PathVariable UUID eventId,
            @Valid @RequestBody CreateOrUpdateRsvpRequest request
    ) {
        return RsvpResponse.from(rsvpService.createOrUpdateRsvp(eventId, principal.getUsername(), request));
    }

    @GetMapping("/rsvp/me")
    public RsvpResponse getMyRsvp(
            @AuthenticationPrincipal CurrentUserPrincipal principal,
            @PathVariable UUID eventId
    ) {
        return RsvpResponse.from(rsvpService.getMyRsvp(eventId, principal.getUsername()));
    }

    @GetMapping("/rsvps")
    public List<RsvpResponse> listEventRsvps(
            @AuthenticationPrincipal CurrentUserPrincipal principal,
            @PathVariable UUID eventId
    ) {
        return rsvpService.listEventRsvps(eventId, principal.getUsername()).stream()
                .map(RsvpResponse::from)
                .toList();
    }

    @GetMapping("/rsvps/summary")
    public EventRsvpSummaryResponse getSummary(
            @AuthenticationPrincipal CurrentUserPrincipal principal,
            @PathVariable UUID eventId
    ) {
        return rsvpService.getSummary(eventId, principal.getUsername());
    }
}

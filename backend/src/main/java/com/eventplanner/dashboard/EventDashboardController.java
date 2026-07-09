package com.eventplanner.dashboard;

import com.eventplanner.dashboard.dto.EventHomeResponse;
import com.eventplanner.dashboard.dto.HostDashboardResponse;
import com.eventplanner.security.CurrentUserPrincipal;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/events/{eventId}")
@Tag(name = "Dashboard")
public class EventDashboardController {

    private final EventDashboardService eventDashboardService;

    public EventDashboardController(EventDashboardService eventDashboardService) {
        this.eventDashboardService = eventDashboardService;
    }

    @GetMapping("/home")
    public EventHomeResponse getEventHome(
            @AuthenticationPrincipal CurrentUserPrincipal principal,
            @PathVariable UUID eventId
    ) {
        return eventDashboardService.getEventHome(eventId, principal.getUsername());
    }

    @GetMapping("/host-dashboard")
    public HostDashboardResponse getHostDashboard(
            @AuthenticationPrincipal CurrentUserPrincipal principal,
            @PathVariable UUID eventId
    ) {
        return eventDashboardService.getHostDashboard(eventId, principal.getUsername());
    }
}

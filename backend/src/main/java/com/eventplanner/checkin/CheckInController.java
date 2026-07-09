package com.eventplanner.checkin;

import com.eventplanner.checkin.dto.CheckInRequest;
import com.eventplanner.checkin.dto.CheckInResponse;
import com.eventplanner.checkin.dto.EventCheckInSummaryResponse;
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
@Tag(name = "Check-in")
public class CheckInController {

    private final CheckInService checkInService;

    public CheckInController(CheckInService checkInService) {
        this.checkInService = checkInService;
    }

    @PostMapping("/check-in")
    public CheckInResponse selfCheckIn(
            @AuthenticationPrincipal CurrentUserPrincipal principal,
            @PathVariable UUID eventId,
            @Valid @RequestBody CheckInRequest request
    ) {
        return CheckInResponse.from(checkInService.selfCheckIn(eventId, principal.getUsername(), request));
    }

    @PostMapping("/check-ins/{userId}")
    public CheckInResponse hostCheckIn(
            @AuthenticationPrincipal CurrentUserPrincipal principal,
            @PathVariable UUID eventId,
            @PathVariable UUID userId,
            @Valid @RequestBody CheckInRequest request
    ) {
        return CheckInResponse.from(checkInService.hostCheckIn(eventId, userId, principal.getUsername(), request));
    }

    @GetMapping("/check-ins/me")
    public CheckInResponse getMyCheckIn(
            @AuthenticationPrincipal CurrentUserPrincipal principal,
            @PathVariable UUID eventId
    ) {
        return CheckInResponse.from(checkInService.getMyCheckIn(eventId, principal.getUsername()));
    }

    @GetMapping("/check-ins")
    public List<CheckInResponse> listEventCheckIns(
            @AuthenticationPrincipal CurrentUserPrincipal principal,
            @PathVariable UUID eventId
    ) {
        return checkInService.listEventCheckIns(eventId, principal.getUsername()).stream()
                .map(CheckInResponse::from)
                .toList();
    }

    @GetMapping("/check-ins/summary")
    public EventCheckInSummaryResponse getSummary(
            @AuthenticationPrincipal CurrentUserPrincipal principal,
            @PathVariable UUID eventId
    ) {
        return checkInService.getSummary(eventId, principal.getUsername());
    }
}
